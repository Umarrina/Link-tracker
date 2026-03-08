package backend.academy.linktracker.bot.command;

public class TrackCommand implements Command {
    @Override
    public String execute() {
        return "Введите ссылку, которую хотите отслеживать.";
    }
}
