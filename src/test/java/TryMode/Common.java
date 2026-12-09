package TryMode;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
@RequestMapping("/test/index")
public class Common {
    public static void main(String[] args) {
        SpringApplication.run(Common.class, args);
    }
//    @GetMapping
//    public String index(){
//        return "一个字符串";
//    }

    @GetMapping("/{id}")
    public long index1(@PathVariable long id){
        System.out.println("1111");
        return id ;
    }
    @GetMapping
    public String index(@RequestParam long id,@RequestParam String name){
        System.out.printf("id=%d name=%s\n",id,name);
        return "1111";
    }
}
