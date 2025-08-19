package controller;

import mg.ituprom16.annotation.Controller;
import mg.ituprom16.annotation.Get;
import mg.ituprom16.annotation.Match;
import mg.ituprom16.utils.ModelAndView;
import model.Personne;

@Controller
public class DeptController {

    @Get(url = "/dept")
    public ModelAndView getDepartement(@Match(param = "pers") Personne personne,String name,String age){
        ModelAndView modelAndView = new ModelAndView("/dept.jsp");
        modelAndView.addObject("personne", personne);
        modelAndView.addObject("nom", name);
        modelAndView.addObject("age", age);
        return modelAndView;
    }
}
