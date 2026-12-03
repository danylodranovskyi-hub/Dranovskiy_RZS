package com.example.games.service;
import com.example.games.domain.Game; import com.example.games.dto.*; import com.example.games.exception.GameNotFoundException; import com.example.games.repository.GameRepository;
import org.springframework.data.domain.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.List;
@Service @Transactional
public class GameServiceImpl implements GameService {
  private final GameRepository repository; private final GameMapper mapper;
  public GameServiceImpl(GameRepository repository, GameMapper mapper){this.repository=repository;this.mapper=mapper;}
  private PageDto<GameResponse> toDto(Page<Game> p){ return new PageDto<>(p.getContent().stream().map(mapper::toResponse).toList(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages()); }
  @Override @Transactional(readOnly=true) public PageDto<GameResponse> page(Pageable pageable){ return toDto(repository.findAll(pageable)); }
  @Override @Transactional(readOnly=true) public PageDto<GameResponse> pageByGenre(String genre, Pageable pageable){ return toDto(repository.findByGenreContainingIgnoreCase(genre,pageable)); }
  @Override @Transactional(readOnly=true) public List<GameResponse> search(String q){ return repository.searchFullText(q).stream().map(mapper::toResponse).toList(); }
  @Override @Transactional(readOnly=true) public GameResponse findById(Long id){ return mapper.toResponse(repository.findById(id).orElseThrow(() -> new GameNotFoundException(id))); }
  @Override public GameResponse create(GameRequest r){ return mapper.toResponse(repository.save(mapper.toEntity(r))); }
  @Override public GameResponse update(Long id, GameRequest r){ Game g=repository.findById(id).orElseThrow(() -> new GameNotFoundException(id)); mapper.update(g,r); return mapper.toResponse(repository.save(g)); }
  @Override public void delete(Long id){ if(!repository.existsById(id)) throw new GameNotFoundException(id); repository.deleteById(id); }
}
