package com.example.supportticketapi.observability;

import com.example.supportticketapi.config.StorageProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplicationInfoContributor implements InfoContributor {

    private final StorageProperties storageProperties;

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("supportTicketApi", java.util.Map.of(
                "security", "JWT",
                "storageProvider", storageProperties.provider(),
                "supportedRoles", List.of("USER", "TECHNICIAN", "ADMIN"),
                "workflowEnabled", true
        ));
    }
}
