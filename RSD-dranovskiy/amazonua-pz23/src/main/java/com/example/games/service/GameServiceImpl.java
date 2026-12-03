package com.example.games.service;
import com.example.games.domain.Game;
import com.example.games.dto.*;
import com.example.games.exception.GameNotFoundException;
import com.example.games.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class GameServiceImpl implements GameService {
    private final GameRepository repository;
    private final GameMapper mapper;
    public GameServiceImpl(GameRepository repository, GameMapper mapper){ this.repository = repository; this.mapper = mapper; }

    @Override @Transactional(readOnly = true)
    public List<GameResponse> findAll(){ return repository.findAll().stream().map(mapper::toResponse).toList(); }

    @Override @Transactional(readOnly = true)
    public PageDto<GameResponse> page(Pageable pageable){ return toPageDto(repository.findAll(pageable)); }

    @Override @Transactional(readOnly = true)
    public PageDto<GameResponse> pageByGenre(String genre, Pageable pageable){ return toPageDto(repository.findByGenreContainingIgnoreCase(genre, pageable)); }

    private PageDto<GameResponse> toPageDto(Page<Game> page){
        return new PageDto<>(page.getContent().stream().map(mapper::toResponse).toList(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override @Transactional(readOnly = true)
    public GameResponse findById(Long id){ return mapper.toResponse(repository.findById(id).orElseThrow(() -> new GameNotFoundException(id))); }

    @Override
    public GameResponse create(GameRequest request){ return mapper.toResponse(repository.save(mapper.toEntity(request))); }

    @Override
    public GameResponse update(Long id, GameRequest request){
        Game g = repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        mapper.update(g, request);
        return mapper.toResponse(repository.save(g));
    }

    @Override
    public void delete(Long id){
        if(!repository.existsById(id)) throw new GameNotFoundException(id);
        repository.deleteById(id);
    }
}
