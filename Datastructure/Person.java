package Datastructure;


/**
 * Verantwortliche/r für irgendetwas - kann für Beziehungen oder später für Elemente eingesetzt werden.
 * 
 * @author Stefan Hildebrand
 * @version 0.2
 */
public class Person
{
    private String firstname;
    private String lastname;
    private String title;
    
    private String saveID;
    
    public Person (String firstname, String lastname)
    {
        this.firstname = firstname;
        this.lastname = lastname;
        title = "";
    }
    public Person (String firstname, String lastname, String title)
    {
        this (firstname, lastname);
        this.title = title;
    }

    public String getLastName()
    {
        return lastname;
    }
    public String getFirstName()
    {
        return firstname;
    }
    public String getTitle ()
    {
        return title;
    }
    public String getInitials ()
    {
        if (firstname.length() > 0)
        return title + " " + firstname.charAt(0) + ". "+ lastname;
        return lastname;
    }
    public String getSaveID ()
    {
        return saveID;
    }
    public void setSaveID (String saveID)
    {
        this.saveID = saveID;
    }
}
