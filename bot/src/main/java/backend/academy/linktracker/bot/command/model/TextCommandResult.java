package backend.academy.linktracker.bot.command.model;

public record TextCommandResult (String text) implements CommandResult {
    @Override
    public String getText() {
        return text;
    }
}
