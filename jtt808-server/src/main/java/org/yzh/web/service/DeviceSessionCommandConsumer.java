package org.yzh.web.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeviceSessionCommandConsumer
{
    private final DeviceSessionManager sessions;

    public record Command(String action, String sim, String connectionId, long expiresAt) {}

    @RabbitListener(queuesToDeclare = @Queue(value = "jt808.sessions.v1", durable = "false", autoDelete = "true"))
    public Object handle(Command command)
    {
        if (command.expiresAt() < System.currentTimeMillis()) return false;
        if ("list".equals(command.action())) return sessions.online();
        return "disconnect".equals(command.action())
            && sessions.disconnectCurrent(command.sim(), command.connectionId());
    }
}
