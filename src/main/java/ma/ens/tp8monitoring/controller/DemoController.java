package ma.ens.tp8monitoring.controller;
import ma.ens.tp8monitoring.service.DemoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController
public class DemoController {
    private final DemoService service;
    public DemoController(DemoService service){this.service=service;}
    @GetMapping("/")
    public String home(){return "Spring Monitoring App — /process, /actuator/health, /actuator/prometheus";}
    @GetMapping("/process")
    public String process(@RequestParam(name="delayMs",defaultValue="500") long delayMs,
                          @RequestParam(name="fail",defaultValue="false") boolean fail){
        if(delayMs<0||delayMs>5000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"delayMs entre 0 et 5000");
        return service.processData(delayMs,fail);
    }
}
