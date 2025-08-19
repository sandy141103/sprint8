package mg.ituprom16.utils;

public class Mapping {
    String className;
    String methodName;

    public String getClassName()
    {
        return this.className;
    }
    public String getMethodName()
    {
        return this.methodName;
    }
    public Mapping(String className,String methodName){
        this.className=className;
        this.methodName=methodName;
    }
    
}
