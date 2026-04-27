package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.service.LinkMessageFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListCommandTest extends BaseBotUnitTest {

    private ScrapperClient scrapperClient;
    private LinkMessageFormatter linkMessageFormatter;
    private ListCommand listCommand;
    private final Long chatId = 123L;

    @BeforeEach
    void setUp() {
        // ARRANGE
        scrapperClient = mock(ScrapperClient.class);
        linkMessageFormatter = mock(LinkMessageFormatter.class);
        // Настройка мока getMessage.execute для метода getDescription()
        when(getMessage.execute("command.list.description")).thenReturn("command.list.description");
        listCommand = new ListCommand(messageSource, getMessage, scrapperClient, linkMessageFormatter);
    }

    @Test
    void shouldReturnEmptyMessageWhenNoLinks() {
        // ARRANGE
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(Collections.emptyList(), 0));
        when(linkMessageFormatter.formatList(Collections.emptyList(), null)).thenReturn("command.list.empty");
        CommandContext ctx = new CommandContext(chatId, "/list");
        // ACT
        CommandResult result = listCommand.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.list.empty");
    }

    @Test
    void shouldReturnFormattedList() {
        // ARRANGE
        Set<String> tags = Set.of("work");
        LinkResponse link1 = new LinkResponse(1L, "url1", tags);
        LinkResponse link2 = new LinkResponse(2L, "url2", Collections.emptySet());
        List<LinkResponse> links = List.of(link1, link2);
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(links, 2));
        when(linkMessageFormatter.formatList(links, null)).thenReturn("formatted list");
        CommandContext ctx = new CommandContext(chatId, "/list");
        // ACT
        CommandResult result = listCommand.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("formatted list");
    }

    @Test
    void shouldFilterByTag() {
        // ARRANGE
        Set<String> tags = Set.of("work");
        LinkResponse link = new LinkResponse(1L, "url1", tags);
        List<LinkResponse> links = List.of(link);
        when(scrapperClient.getLinks(chatId, "work")).thenReturn(new ListLinksResponse(links, 1));
        when(linkMessageFormatter.formatList(links, "work")).thenReturn("filtered list");
        CommandContext ctx = new CommandContext(chatId, "/list work");
        // ACT
        CommandResult result = listCommand.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("filtered list");
    }

    @Test
    void shouldTreatEmptyTagAsNull() {
        // ARRANGE
        when(scrapperClient.getLinks(chatId, null)).thenReturn(new ListLinksResponse(Collections.emptyList(), 0));
        CommandContext ctx = new CommandContext(chatId, "/list   ");
        // ACT
        listCommand.execute(ctx);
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
