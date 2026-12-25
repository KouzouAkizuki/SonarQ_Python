import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IssueFormatTest {
    @Test void cero_da_minutos() {
        assertEquals("0min", Issue.formatMinutesToTime(0));
    }
    @Test void un_dia_laboral() {
        assertEquals("1d", Issue.formatMinutesToTime(8 * 60));
    }
    @Test void un_dia_y_media_hora() {
        assertEquals("1d 30min", Issue.formatMinutesToTime(8 * 60 + 30));
    }
    @Test void media_hora() {
        assertEquals("30min", Issue.formatMinutesToTime(30));
    }
}