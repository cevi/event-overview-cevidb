import { test, expect, Page } from '@playwright/test';

// Smoke tests against the deployed application with real, daily changing data.
// They must therefore never assert on specific events or totals, but derive the
// expected values from what the application currently shows.

// the header row only has column headers, no cells
const eventRows = (page: Page) =>
  page.getByRole('row').filter({ has: page.getByRole('cell') });

// e.g. "1 – 10 von 168"
const rangeLabel = (page: Page) =>
  page.locator('.mat-mdc-paginator-range-label');

async function totalEvents(page: Page): Promise<number> {
  const label = await rangeLabel(page).innerText();
  return Number(/\d+$/.exec(label.trim())?.[0]);
}

/** Opens the overview, waits for the events and returns the range label. */
async function openOverview(page: Page): Promise<string> {
  await page.goto('/');
  await expect(rangeLabel(page)).toHaveText(/\b1 – 10 von \d+/);
  await expect(eventRows(page)).toHaveCount(10);
  return rangeLabel(page).innerText();
}

test.describe('production smoke test', () => {
  test('shows events and different ones on page 2', async ({ page }) => {
    await openOverview(page);
    const firstPage = await eventRows(page).allInnerTexts();

    await page.getByRole('button', { name: 'Nächste Seite' }).click();

    await expect(rangeLabel(page)).toHaveText(/\b11 – \d+ von \d+/);
    await expect(eventRows(page)).not.toHaveCount(0);
    await expect
      .poll(async () => {
        const secondPage = await eventRows(page).allInnerTexts();
        return secondPage.filter(row => firstPage.includes(row));
      }, 'events of page 1 that are still shown on page 2')
      .toEqual([]);
  });

  test('filters by organisation and resets the filter', async ({ page }) => {
    const unfilteredLabel = await openOverview(page);
    const unfilteredTotal = await totalEvents(page);
    const organisation = (
      await eventRows(page).first().getByRole('cell').first().innerText()
    ).trim();

    await page.getByRole('button', { name: 'Weitere Filter' }).click();
    const dialog = page.getByRole('dialog');
    await dialog
      .locator('.filter-modal__row')
      .filter({ hasText: 'Organisation' })
      .getByRole('combobox')
      .click();
    await page.getByRole('option', { name: organisation, exact: true }).click();
    await page.keyboard.press('Escape');
    await dialog.getByRole('button', { name: 'Schliessen' }).click();
    await expect(dialog).toBeHidden();

    await expect(rangeLabel(page)).not.toHaveText(unfilteredLabel);
    await expect(eventRows(page)).not.toHaveCount(0);
    await expect(
      eventRows(page).filter({
        hasNot: page.getByRole('cell', { name: organisation, exact: true }),
      })
    ).toHaveCount(0);
    expect(await totalEvents(page)).toBeLessThan(unfilteredTotal);

    await page.getByRole('button', { name: 'Filter zurücksetzen' }).click();

    await expect(rangeLabel(page)).toHaveText(unfilteredLabel);
  });

  test('switches the language to French', async ({ page }) => {
    await openOverview(page);
    await expect(
      page.getByRole('heading', { name: 'Cevi Anlass- und Kursübersicht' })
    ).toBeVisible();

    await page
      .getByRole('button', { name: 'Auf Französisch wechseln' })
      .click();

    await expect(page).toHaveURL(/\/fr\/$/);
    await expect(
      page.getByRole('heading', { name: 'Aperçu des événements et cours Cevi' })
    ).toBeVisible();
    await expect(
      page.getByRole('button', { name: 'Plus de filtres' })
    ).toBeVisible();
    await expect(
      page.getByRole('columnheader', { name: 'Date de début' })
    ).toBeVisible();
    await expect(rangeLabel(page)).toHaveText(/\b1 – 10 de \d+/);
  });

  test('filters with a popular filter', async ({ page }) => {
    const unfilteredLabel = await openOverview(page);
    const unfilteredTotal = await totalEvents(page);

    // The course type isn't visible in the table. Whether the right courses are
    // shown can therefore only be verified with the response of the backend.
    const filteredResponse = page.waitForResponse(
      response =>
        response.request().method() === 'POST' &&
        new URL(response.url()).pathname === '/events'
    );
    // of all popular filters the one with courses planned furthest ahead
    await page.getByText('J+S-Leiter/-in werden', { exact: true }).click();

    await expect(page).toHaveURL(/[?&]kursart=/);
    const courseTypes = new URL(page.url()).searchParams.getAll('kursart');
    const courses: { kind: string }[] = await (await filteredResponse).json();
    expect(courses.length).toBeGreaterThan(0);
    expect(courses.length).toBeLessThan(unfilteredTotal);
    expect(courses.filter(c => !courseTypes.includes(c.kind))).toEqual([]);

    await expect(rangeLabel(page)).not.toHaveText(unfilteredLabel);
    await expect(eventRows(page)).not.toHaveCount(0);
    expect(await totalEvents(page)).toBe(courses.length);
  });
});
