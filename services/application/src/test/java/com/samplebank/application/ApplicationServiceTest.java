package com.samplebank.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ApplicationServiceTest {
    @Autowired ApplicationService applications;
    @MockitoBean ServiceClients clients;
    private final ApplicationForm form = new ApplicationForm("Example User","user@example.com","SALARIED",
        BigDecimal.TEN,0,"PASSPORT","DEMO-ID-12");

    @Test void noCardForPendingDocuments() {
        when(clients.rate(form)).thenReturn(new ServiceClients.Decision(50,"DOCUMENTS_REQUIRED",null,null,false));
        var receipt = applications.apply(form,"owner");
        assertNull(receipt.demoCredentials());
        verify(clients,never()).issue(anyString(),any(),any());
        assertEquals("DOCUMENTS_REQUIRED", applications.status(receipt.applicationId(),"owner").status());
        assertThrows(Failure.class, () -> applications.status(receipt.applicationId(),"someone-else"));
    }
    @Test void approvalBelongsToSession() {
        var d = new ServiceClients.Decision(300,"APPROVED","GOLD",20000,false);
        when(clients.rate(form)).thenReturn(d);
        when(clients.issue(anyString(),eq(form),eq(d))).thenReturn(new ServiceClients.Issued("one","DEMO-card","demo"));
        var receipt = applications.apply(form,"owner");
        assertEquals("one",applications.status(receipt.applicationId(),"owner").cardId());
        assertThrows(Failure.class, () -> applications.verifyOwner("one","other"));
    }
}
