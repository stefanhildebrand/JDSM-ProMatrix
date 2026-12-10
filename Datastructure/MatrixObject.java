package Datastructure;


public abstract class MatrixObject
{
    protected String name;
    
    protected String description;
    protected Person responsible;
    protected String[] annotations;
    
    public MatrixObject(String name, String description, Person responsible, String[] annotations)
    {
        this.name = name; 
        this.description = description;
        this.responsible = responsible;
        this.annotations = annotations;
    }
    public MatrixObject()
    {
        
    }
    
    public abstract MatrixObject copy ();
   
    public String getName ()
    {
        return name;
    }
    public String getDescription ()
    {
        return description;
    }
    public Person getResponsible ()
    {
        return responsible;
    }
    public String[] getAnnotations ()
    {
        return annotations;
    }
    public String getAnnotationAt (int index) throws ArrayIndexOutOfBoundsException
    {
        return annotations[index];
    }
    public int getAnnotationsCount ()
    {
        if (annotations == null) return 0;
        return annotations.length;
    }
    

    public void setName (String name)
    {
        this.name = name;
    }
    public void setDescription (String description)
    {
        this.description = description;
    }
    public void setResponsible (Person responsible)
    {
        this.responsible = responsible;
    }
    public void setAnnotations (String[] annotations)
    {
        this.annotations = annotations;
    }
    public void setAnnotationsAt (String annotation, int index) throws ArrayIndexOutOfBoundsException
    {
        annotations [index] = annotation;
    }
    
    public String toString()
    {
        return (name + "\n" + description);
    }
    public String getStringRepresentation ()
    {
        String rep = name;
        return rep;
    }
}
