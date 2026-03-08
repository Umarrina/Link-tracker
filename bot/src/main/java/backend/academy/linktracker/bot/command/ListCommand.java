package backend.academy.linktracker.bot.command;

public class ListCommand implements Command {
    @Override
    public String execute() {
        return "Ваши отслеживаемые ссылки:\n";
    }
}
