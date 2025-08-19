package controller;

import mg.ituprom16.annotation.Controller;
import mg.ituprom16.annotation.Get;
@Controller
public class HelloController {

    @Get(url = "/lister")
    public String getListe(){
        return "Hello entry";
    }
    @Get(url = "/get1")
    public String getListe(String age){
        return "get1";
    }
}
