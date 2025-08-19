package mg.ituprom16.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mg.ituprom16.annotation.Controller;
import mg.ituprom16.utils.Mapping;
import mg.ituprom16.utils.ModelAndView;
import mg.ituprom16.controller.PackageUtils;

public class FrontController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private String packageSource;
    private List<Class<?>> lsController;
    private HashMap<String, Mapping> listeMapping;

    @Override
    public void init() throws ServletException {
        try {
            this.packageSource = this.getInitParameter("package-source");
            getControllers();
        } catch (NullPointerException e) {
            throw new ServletException("Package not found", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(e.getMessage());
        }
    }

    public void getControllers() throws Exception {
        ServletContext context = getServletContext();
        String classpath = context.getResource(this.packageSource).getPath();
        this.lsController = PackageUtils.getClassesByAnnotation(classpath, Controller.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    public static Map<String, String> all_parameters(HttpServletRequest request) {
        Map<String, String[]> paramsBrut = request.getParameterMap();
        Map<String, String> toReturn = new HashMap<>();
        Set<String> cles = paramsBrut.keySet();
        for (String key : cles) {
            toReturn.put(key, paramsBrut.get(key)[0]);
        }
        return toReturn;
    }

    public static String get_the_get(String resource) {
        String[] path = resource.split("/"); // séparer par /
        String url = "/" + path[path.length - 1].trim(); // enlever nom du projet
        if (path.length < 3) {
            url = "/";
        }
        return url;
    }

    public void processRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        PrintWriter writer = resp.getWriter();
        this.listeMapping = new HashMap<>();
        String[] path = req.getRequestURI().split("/"); // séparer par /
        String url = "/" + path[path.length - 1].trim(); // enlever nom du projet
        if (path.length < 3) {
            url = "/";
        }
        try {
            PackageUtils.scan_all_url(lsController, listeMapping, url.trim());
            if (listeMapping.isEmpty()) {
                throw new IllegalArgumentException("URL NOT FOUND");
            }
            for (Map.Entry<String, Mapping> hashEntry : listeMapping.entrySet()) {
                Mapping mapping = hashEntry.getValue();
                Map<String, String> allParameters = all_parameters(req); // tous les paramètres du formulaire
                Object resultOfInvoke = PackageUtils.invokeMethodObject(mapping, req.getRequestURL().toString(), allParameters);
                if (resultOfInvoke instanceof String) {
                    String toPrint = (String) resultOfInvoke;
                    writer.write("Value of url : " + toPrint + "\n");
                } else if (resultOfInvoke instanceof ModelAndView) {
                    ModelAndView modelAndView = (ModelAndView) resultOfInvoke;
                    HashMap<String, Object> data = (HashMap<String, Object>) modelAndView.getData();
                    RequestDispatcher dispatcher = req.getRequestDispatcher(modelAndView.getUrl());
                    for (Map.Entry<String, Object> entry : data.entrySet()) {
                        req.setAttribute(entry.getKey(), entry.getValue());
                    }
                    dispatcher.forward(req, resp);
                } else {
                    throw new Exception("TYPE NOT RECOGNIZED");
                }
            }
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
