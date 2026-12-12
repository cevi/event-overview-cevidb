package ch.cevi.db.adapter.hitobito;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.core.io.DefaultResourceLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HitobitoConfigTest {
    private final HitobitoConfig sut = new HitobitoConfig();

    @Test
    void should_reject_a_missing_token_file(@TempDir Path dir) {
        String missing = dir.resolve("missing").toString();
        assertThatThrownBy(() -> sut.hitobitoApiProvider("db.cevi.ch", 1, missing))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_create_the_api_from_a_token_file(@TempDir Path dir) throws IOException {
        Path token = Files.writeString(dir.resolve("token"), "abc\n");
        assertThat(sut.hitobitoApiProvider("db.cevi.ch", 1, token.toString())).isInstanceOf(HitobitoApi.class);
    }

    @Test
    void should_create_the_fake_and_provider() throws IOException {
        HitobitoApiProvider fake = sut.hitobitoFake(new DefaultResourceLoader(), JsonMapper.builder().build());
        assertThat(fake.getEventPages()).hasSize(3);
        assertThat(sut.hitobitoProvider(fake, new String[]{"A"}, new String[]{"B"})).isNotNull();
    }
}
