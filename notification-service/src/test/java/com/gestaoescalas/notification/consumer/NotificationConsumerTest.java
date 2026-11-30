package com.gestaoescalas.notification.consumer;

import com.gestaoescalas.notification.dto.ShiftEventDTO;
import com.gestaoescalas.notification.enums.ShiftEventType;
import com.gestaoescalas.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationConsumerTest {


    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationConsumer notificationConsumer;


    @Test
    void shouldForwardReceivedEventToNotificationService(){

        ShiftEventDTO event = new ShiftEventDTO(
                ShiftEventType.SHIFT_CREATED,
                10L,
                null,
                25L,
                LocalDateTime.parse("2026-11-30T08:00:00"),
                LocalDateTime.parse("2026-11-30T17:00:00"),
                LocalDateTime.parse("2026-11-29T14:30:00")
        );

        notificationConsumer.receiveEvent(event);

        verify(notificationService, times(1)).processEvent(event);
    }

    @Test
    void shouldForwardCancelledShiftEventToNotificationService() {


        ShiftEventDTO event = new ShiftEventDTO(
                ShiftEventType.SHIFT_CANCELLED,
                15L,
                25L,
                null,
                LocalDateTime.parse("2026-11-30T08:00:00"),
                LocalDateTime.parse("2026-11-30T17:00:00"),
                LocalDateTime.parse("2026-11-29T14:30:00")
        );


        notificationConsumer.receiveEvent(event);


        verify(notificationService, times(1)).processEvent(event);
    }

    @Test
    void shouldNotCallNotificationServiceMoreThanOnce() {


        ShiftEventDTO event = new ShiftEventDTO(
                ShiftEventType.SWAP_APPROVED,
                20L,
                25L,
                30L,
                LocalDateTime.parse("2026-11-30T08:00:00"),
                LocalDateTime.parse("2026-11-30T17:00:00"),
                LocalDateTime.parse("2026-11-29T14:30:00")
        );


        notificationConsumer.receiveEvent(event);


        verify(notificationService, times(1)).processEvent(event);
        verifyNoMoreInteractions(notificationService);
    }
}
