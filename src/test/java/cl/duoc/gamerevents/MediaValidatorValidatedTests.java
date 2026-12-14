package cl.duoc.gamerevents;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import cl.duoc.gamerevents.service.MediaValidator.Validated;

/**
 * El record Validated guarda un byte[]: debe compararse por contenido, no por referencia
 * (Sonar java:S6218).
 */
class MediaValidatorValidatedTests {

    @Test
    void sameContentInDifferentArraysIsEqual() {
        var first = new Validated("image/png", new byte[] {1, 2, 3});
        var second = new Validated("image/png", new byte[] {1, 2, 3});

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void differentContentIsNotEqual() {
        var first = new Validated("image/png", new byte[] {1, 2, 3});

        assertThat(first).isNotEqualTo(new Validated("image/png", new byte[] {1, 2, 4}));
        assertThat(first).isNotEqualTo(new Validated("image/jpeg", new byte[] {1, 2, 3}));
    }

    /** Un video puede pesar 20 MB: el texto muestra el tamaño, no el contenido del archivo. */
    @Test
    void toStringShowsTypeAndSizeInsteadOfRawBytes() {
        var media = new Validated("video/mp4", new byte[] {9, 8, 7});

        assertThat(media.toString())
                .isEqualTo("Validated[contentType=video/mp4, bytes=3 bytes]");
    }
}
