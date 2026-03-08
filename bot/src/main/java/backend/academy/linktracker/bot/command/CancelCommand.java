package backend.academy.linktracker.bot.command;

public class CancelCommand implements Command {
    @Override
    public String execute() {
        return "Операция отменена.";
    }
}
