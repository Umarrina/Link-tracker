package backend.academy.linktracker.bot.command;

public class HelpCommand implements Command {
    @Override
    public String execute() {
        return "" +
            "/start - приветствие и начало работы\n" +
            "/help - вывод списка доступных команд";
    }
}
