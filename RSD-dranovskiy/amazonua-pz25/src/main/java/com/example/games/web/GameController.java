package com.example.games.web;
import com.example.games.dto.*; import com.example.games.service.GameService; import jakarta.validation.Valid; import org.springframework.data.domain.Pageable; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/games")
public class GameController {
  private final GameService service; public GameController(GameService service){this.service=service;}
  @GetMapping("/page") public PageDto<GameResponse> page(Pageable pageable, @RequestParam(required=false) String genre){ return (genre!=null && !genre.isBlank()) ? service.pageByGenre(genre,pageable) : service.page(pageable); }
  @GetMapping("/search") public List<GameResponse> search(@RequestParam String q){ return service.search(q); }
  @GetMapping("/{id}") public GameResponse findById(@PathVariable Long id){ return service.findById(id); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public GameResponse create(@Valid @RequestBody GameRequest r){ return service.create(r); }
  @PutMapping("/{id}") public GameResponse update(@PathVariable Long id, @Valid @RequestBody GameRequest r){ return service.update(id,r); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){ service.delete(id); }
}
