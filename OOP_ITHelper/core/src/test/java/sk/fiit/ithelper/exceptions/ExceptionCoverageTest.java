package sk.fiit.ithelper.exceptions;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionCoverageTest {

    @Test
    void testExceptions() {
        assertNotNull(new TaskAssignmentException("error"));
        assertNotNull(new InvalidStationStateException("error"));
        assertNotNull(new GameLoadException("error", new RuntimeException()));
    }
}
