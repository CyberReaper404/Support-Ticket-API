package com.example.supportticketapi.observability;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationMetricsListener {

    private final MeterRegistry meterRegistry;

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        meterRegistry.counter("support.auth.login.success").increment();
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        meterRegistry.counter("support.auth.login.failure").increment();
    }
}
