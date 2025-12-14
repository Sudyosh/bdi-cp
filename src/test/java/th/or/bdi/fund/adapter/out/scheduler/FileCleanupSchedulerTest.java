package th.or.bdi.fund.adapter.out.scheduler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import th.or.bdi.fund.scheduler.FileCleanupScheduler;
import th.or.bdi.fund.service.file.FileCleanupService;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileCleanupSchedulerTest {

    @Mock
    private FileCleanupService fileCleanupService;

    @InjectMocks
    private FileCleanupScheduler fileCleanupScheduler;

    @Test
    void scheduledFileCleanup_WhenEnabled_ShouldCallCleanupService() {
        // Arrange
        ReflectionTestUtils.setField(fileCleanupScheduler, "cleanupEnabled", true);

        // Act
        fileCleanupScheduler.scheduledFileCleanup();

        // Assert
        verify(fileCleanupService, times(1)).cleanupUnusedExpiredFiles();
    }

    @Test
    void scheduledFileCleanup_WhenDisabled_ShouldNotCallCleanupService() {
        // Arrange
        ReflectionTestUtils.setField(fileCleanupScheduler, "cleanupEnabled", false);

        // Act
        fileCleanupScheduler.scheduledFileCleanup();

        // Assert
        verify(fileCleanupService, never()).cleanupUnusedExpiredFiles();
    }

    @Test
    void scheduledFileCleanup_WhenExceptionOccurs_ShouldNotThrowException() {
        // Arrange
        ReflectionTestUtils.setField(fileCleanupScheduler, "cleanupEnabled", true);
        doThrow(new RuntimeException("Test exception")).when(fileCleanupService).cleanupUnusedExpiredFiles();

        // Act & Assert
        // ไม่ควร throw exception
        fileCleanupScheduler.scheduledFileCleanup();
    }
}
