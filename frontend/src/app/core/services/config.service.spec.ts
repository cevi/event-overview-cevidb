import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ConfigService } from './config.service';

describe('ConfigService', () => {
  let http: HttpTestingController;
  let sut: ConfigService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    sut = TestBed.inject(ConfigService);
  });

  afterEach(() => http.verify());

  it('has an empty apiUri before load', () => {
    expect(sut.apiUri).toBe('');
  });

  it('loads the apiUri from assets/config.json', () => {
    let completed = false;
    sut.load().subscribe(() => (completed = true));
    http.expectOne('assets/config.json').flush({ apiUri: 'http://api' });
    expect(completed).toBe(true);
    expect(sut.apiUri).toBe('http://api');
  });
});
