package backend.academy.linktracker.bot.command;

public class StartCommand implements Command {
    @Override
    public String execute() {
        return "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
    }
}
