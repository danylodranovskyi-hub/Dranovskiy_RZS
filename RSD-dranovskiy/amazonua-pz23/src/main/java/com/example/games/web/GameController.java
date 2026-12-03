package com.example.games.web;
import com.example.games.dto.*;
import com.example.games.service.GameService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService service;
    public GameController(GameService service){ this.service = service; }

    @GetMapping public List<GameResponse> findAll(){ return service.findAll(); }

    @GetMapping("/page")
    public PageDto<GameResponse> page(Pageable pageable, @RequestParam(required = false) String genre){
        if (genre != null && !genre.isBlank()) return service.pageByGenre(genre, pageable);
        return service.page(pageable);
    }

    @GetMapping("/{id}") public GameResponse findById(@PathVariable Long id){ return service.findById(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public GameResponse create(@Valid @RequestBody GameRequest request){ return service.create(request); }

    @PutMapping("/{id}")
    public GameResponse update(@PathVariable Long id, @Valid @RequestBody GameRequest request){ return service.update(id, request); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){ service.delete(id); }
}
