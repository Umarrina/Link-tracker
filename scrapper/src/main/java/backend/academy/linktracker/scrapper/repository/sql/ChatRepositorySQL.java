package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

public class ChatRepositorySQL implements ChatRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChatRepositorySQL(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Chat> findById(Long id) {
        try {
            Long chatId = jdbcTemplate.queryForObject("select id from chats where id = ?", Long.class, id);
            if (chatId == null) {
                return Optional.empty();
            }
            return Optional.of(new Chat(chatId));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Chat save(Chat chat) {
        jdbcTemplate.update("insert into chats (id)  values (?) on conflict do nothing", chat.getId());
        return chat;
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("delete from chats where id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        try {
            jdbcTemplate.queryForObject("SELECT 1 FROM chats WHERE id = ?", Integer.class, id);
            return true;
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    @Override
    public Collection<Chat> findAll() {
        List<Chat> chats = new ArrayList<>();
        List<Long> ids = jdbcTemplate.queryForList("select * from chats", Long.class);
        for (Long id : ids) {
            chats.add(new Chat(id));
        }
        return chats;
    }
}
