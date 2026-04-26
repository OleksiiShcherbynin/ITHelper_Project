package sk.fiit.ithelper.utils;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * The type Save manager test.
 */
public class SaveManagerTest {

    /**
     * Test save and load.
     */
    @Test
    public void testSaveAndLoad() {

        Files mockFiles = mock(Files.class);
        Gdx.files = mockFiles;

        FileHandle mockHandle = mock(FileHandle.class);
        when(mockFiles.local("savegame.json")).thenReturn(mockHandle);
        when(mockHandle.exists()).thenReturn(true);
        when(mockHandle.readString()).thenReturn("{\"playerScore\":1000,\"elapsedSeconds\":120.0}");

        SaveManager manager = new SaveManager();
        SaveManager.GameStateData data = manager.loadGame();

        assertNotNull(data);
        assertEquals(1000, data.playerScore);
        assertEquals(120.0f, data.elapsedSeconds);

        manager.saveGame(2000, 300, 2, 10.0f, 0.05f);
        verify(mockHandle).writeString(anyString(), eq(false));
    }
}
