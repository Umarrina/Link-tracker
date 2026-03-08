package backend.academy.linktracker.bot.command;

public class UntrackCommand implements Command {
    @Override
    public String execute() {
        return "Введите ссылку, которую хотите перестать отслеживать.";
    }
}
