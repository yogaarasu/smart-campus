package com.smartcampus.websocket;

import com.smartcampus.model.ClassRoom;
import com.smartcampus.model.User;
import com.smartcampus.repository.ClassRoomRepository;
import com.smartcampus.security.AccessGuard;
import com.smartcampus.security.AuthTokenResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Authenticates on CONNECT and enforces class-level access on every SUBSCRIBE. Clients may never SEND. */
@Component
@RequiredArgsConstructor
public class StompAuthInterceptor implements ChannelInterceptor {
    public static final String CLASS_TOPIC = "/topic/class/";
    private final AuthTokenResolver resolver;
    private final ClassRoomRepository classes;
    private final AccessGuard guard;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor acc = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (acc == null || acc.getCommand() == null) return message;

        switch (acc.getCommand()) {
            case CONNECT -> {
                Authentication a = resolver.resolve(acc.getFirstNativeHeader("Authorization"))
                        .orElseThrow(() -> new MessageDeliveryException("Unauthorized"));
                acc.setUser(a);
            }
            case SUBSCRIBE -> {
                if (!(acc.getUser() instanceof Authentication a) || !(a.getPrincipal() instanceof User u))
                    throw new MessageDeliveryException("Unauthorized");
                String dest = acc.getDestination();
                if (dest == null || !dest.startsWith(CLASS_TOPIC)) throw new MessageDeliveryException("Forbidden destination");
                ClassRoom c = classes.findById(dest.substring(CLASS_TOPIC.length()))
                        .orElseThrow(() -> new MessageDeliveryException("Unknown class"));
                if (!guard.canView(u, c)) throw new MessageDeliveryException("Forbidden");
            }
            case SEND -> throw new MessageDeliveryException("Clients cannot publish");
            default -> { }
        }
        return message;
    }
}
