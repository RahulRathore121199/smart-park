
package com.example.smartpark.websocket;

import com.example.smartpark.dto.response.AlertEvent;
import com.example.smartpark.dto.response.SlotEvent;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class SlotEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    // Publish slot event
    public void publishSlotEvent(
            String event,
            Long slotId,
            String slotCode,
            String status,
            Long bookingId) {

        SlotEvent payload = new SlotEvent(
                event,
                slotId,
                slotCode,
                status,
                Instant.now(),
                bookingId
        );

        messagingTemplate.convertAndSend(
                "/topic/slots",
                payload
        );
    }

    // Publish alert event
    public void publishAlert(
            String event,
            Long bookingId,
            String bookingCode,
            Long slotId,
            String slotCode,
            String message) {

        AlertEvent payload = new AlertEvent(
                event,
                bookingId,
                bookingCode,
                slotId,
                slotCode,
                message,
                Instant.now()
        );

        messagingTemplate.convertAndSend(
                "/topic/alerts",
                payload
        );
    }
}
