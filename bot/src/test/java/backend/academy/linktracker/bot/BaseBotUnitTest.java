package backend.academy.linktracker.bot;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.util.GetMessage;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.MessageSource;

public abstract class BaseBotUnitTest {

    @Mock
    protected MessageSource messageSource;

    @BeforeEach
    void baseSetup() {
        MockitoAnnotations.openMocks(this);
        when(messageSource.getMessage(anyString(), any(), any(Locale.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        GetMessage.setTestMessageSource(messageSource);
    }
}
