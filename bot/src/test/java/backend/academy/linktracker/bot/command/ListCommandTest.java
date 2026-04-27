package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.service.LinkMessageFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class ListCommandTest {

    private ScrapperClient scrapperClient;
    private MessageSource messageSource;
    private ListCommand listCommand;
    private LinkMessageFormatter linkMessageFormatter;
    private final Long chatId = 123L;

    @BeforeEach
    void setUp() {
        // ARRANGE
        scrapperClient = mock(ScrapperClient.class);
        messageSource = mock(MessageSource.class);
        linkMessageFormatter = mock(LinkMessageFormatter.class);
        listCommand = new ListCommand(messageSource, scrapperClient, linkMessageFormatter);

        when(messageSource.getMessage(eq("command.list.empty"), any(), any(Locale.class)))
                .thenReturn("command.list.empty");
        when(messageSource.getMessage(eq("command.list.header"), any(), any(Locale.class)))
                .thenReturn("command.list.header");
        when(messageSource.getMessage(eq("command.list.filtered_header"), any(), any(Locale.class)))
                .thenReturn("command.list.filtered_header");
        when(messageSource.getMessage(eq("command.list.description"), any(), any(Locale.class)))
                .thenReturn("command.list.description");

        when(messageSource.getMessage(eq("command.list.item"), any(), any(Locale.class)))
                .thenAnswer(inv -> {
                    Object[] args = inv.getArgument(1);
                    return args[0].toString();
                });

        when(messageSource.getMessage(eq("command.list.item_with_tags"), any(), any(Locale.class)))
                .thenAnswer(inv -> {
                    Object[] args = inv.getArgument(1);
                    return args[0] + " (теги: " + args[1] + ")";
                });
    }

    @Test
    void shouldReturnEmptyMessageWhenNoLinks() {
        // ARRANGE
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(Collections.emptyList(), 0));

        // ACT
        CommandResult result = listCommand.execute(new CommandContext(chatId, "/list"));

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.list.empty");
    }

    @Test
    void shouldReturnFormattedList() {
        // ARRANGE
        Set<String> tags = new HashSet<>();
        tags.add("work");
        LinkResponse link1 = new LinkResponse(1L, "https://github.com/user/repo1", tags);
        LinkResponse link2 = new LinkResponse(2L, "https://github.com/user/repo2", Collections.emptySet());
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(Arrays.asList(link1, link2), 2));

        // ACT
        CommandResult result = listCommand.execute(new CommandContext(chatId, "/list"));
        String text = result.getText();

        // ASSERT
        assertThat(text).contains("command.list.header");
        assertThat(text).contains("https://github.com/user/repo1");
        assertThat(text).contains("(теги: work)");
        assertThat(text).contains("https://github.com/user/repo2");
    }

    @Test
    void shouldFilterByTag() {
        // ARRANGE
        Set<String> tags = new HashSet<>();
        tags.add("work");
        when(scrapperClient.getLinks(chatId, "work"))
                .thenReturn(new ListLinksResponse(
                        Collections.singletonList(new LinkResponse(1L, "https://github.com/user/repo1", tags)), 1));

        // ACT
        CommandResult result = listCommand.execute(new CommandContext(chatId, "/list work"));
        String text = result.getText();

        // ASSERT
        assertThat(text).contains("command.list.filtered_header");
        assertThat(text).contains("https://github.com/user/repo1");
        assertThat(text).contains("(теги: work)");
    }

    @Test
    void shouldTreatEmptyTagAsNull() {
        // ARRANGE
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(Collections.emptyList(), 0));

        // ACT
        listCommand.execute(new CommandContext(chatId, "/list   "));

        // ASSERT
        verify(scrapperClient).getLinks(chatId, null);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = listCommand.getCommand();
        String actualDescription = listCommand.getDescription();

        // ASSERT
        assertThat(actualCommand).isEqualTo("/list");
        assertThat(actualDescription).isEqualTo("command.list.description");
    }
}
