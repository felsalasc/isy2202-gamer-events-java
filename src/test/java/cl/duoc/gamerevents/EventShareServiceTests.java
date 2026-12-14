package cl.duoc.gamerevents;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import cl.duoc.gamerevents.service.EventShareService;

/**
 * URL pública de los eventos compartidos, armada desde PUBLIC_BASE_URL.
 * Fija el comportamiento antes de reemplazar la regex "/+$" (Sonar java:S8786).
 */
class EventShareServiceTests {

    /** Construye el servicio sin Spring: url(id) solo depende de la URL base. */
    private static EventShareService service(String baseUrl) {
        return new EventShareService(null, null, null, baseUrl);
    }

    @Test
    void baseUrlWithoutTrailingSlashIsUsedAsIs() {
        assertThat(service("http://localhost").url(5)).isEqualTo("http://localhost/eventos/5");
    }

    @Test
    void trailingSlashIsRemovedToAvoidDoubleSlash() {
        assertThat(service("https://gamer.example.cl/").url(5)).isEqualTo("https://gamer.example.cl/eventos/5");
    }

    @Test
    void trailingSlashIsRemovedWhenUrlHasPort() {
        assertThat(service("http://localhost:8080/").url(7)).isEqualTo("http://localhost:8080/eventos/7");
    }

    /** Por esta validación nunca llega más de una "/" final al recorte. */
    @Test
    void moreThanOneTrailingSlashIsRejected() {
        assertThatThrownBy(() -> service("https://gamer.example.cl//"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
