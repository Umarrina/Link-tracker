package backend.academy.linktracker.bot.command.model;

public interface Command {
    CommandResult execute(CommandContext commandContext);

    String getCommand();

    String getDescription();
}
