import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



public final class BundleCatalog {
	
	//Location of bundles file
	private static String fileAddress = "backend\\src\\data\\bundles.csv";
	
	private static ArrayList<CourseBundle> BundleCatalog = new ArrayList<CourseBundle>();
	
	public static void init() 
	{
		ArrayList<String>fileData = LoadFile(fileAddress);
		
		for (String i : fileData)
		{
			CourseBundle in = new CourseBundle(i);

			BundleCatalog.add(in);
			
			//in.printBundle();
		}
	}
	
    public static void addBundle(CourseBundle arg) 
    {
    	if (!arg.BundleCart.isEmpty() && arg.courseID != -1 && arg.courseDescription != "")
    	{BundleCatalog.add(arg);}
    	
    	//Save file
    	SaveBundleCatalog(fileAddress);
    	
    	//reload
    	init();
    }
    
    public static void addBundle(int ID, String desc, String argitems) 
    {
    	//---> Verify arguments
    	//Verify items
    	String[]items = argitems.trim().split("-");
    	ArrayList<Integer> tempItemList = new ArrayList<Integer>(); 
    	
    	//Get-verify Items
    	for (String i : items)
    	{
    		int temp = -1;
    		
    		//Convert ID to int
    		try {temp = Integer.parseInt(i);} catch (NumberFormatException e) {temp = -1;}
    		
    		//check to see if is in the catalog
    		if (temp != -1 && StoreCatalog.getByID(temp) != null) {tempItemList.add(temp);}
    		
    	}
    	
    	//If arguments are valid
    	if (ID != -1 && desc != null && desc != "" && !tempItemList.isEmpty())
    	{
    		CourseBundle arg = new CourseBundle(ID, desc, tempItemList);
    		
    		if (!arg.BundleCart.isEmpty())
        	{BundleCatalog.add(arg);}
    		
        	//Save file
        	SaveBundleCatalog(fileAddress);
        	
        	//reload
        	init();
    	}
    	else
    	{System.out.println("addBundle(): Didnt Save, argument(s) invalid");}
    	
    	
    	
    	
    	

    }
	
    private static ArrayList<String> LoadFile(String file) {

        File sourceFile = new File(file);
        ArrayList<String> returnData = new ArrayList<>();

        try (Scanner readFile = new Scanner(sourceFile)) {
        	
        	//Skip head rows
        	String head = readFile.nextLine();
        	
        	//System.out.println(head);

            while (readFile.hasNextLine()) {
            	
                String data = readFile.nextLine();
                
                if (!data.isEmpty())
                {returnData.add(data);}
                
                
                //System.out.println(data);
            }
            
            readFile.close();

            return returnData;

        } catch (FileNotFoundException e) {

            System.out.println("An error occurred.");
            e.printStackTrace();

            return null;
        }
    }
    

    public static void SaveBundleCatalog(String file) {

        try {

            ArrayList<String> existingLines = LoadFile(file);

            String header = "Course ID,Description,Items";

            try (FileWriter writer = new FileWriter(file)) {

            	//Add Head
                writer.write(header);
                
                //New Line
                writer.write(System.lineSeparator());

                for (CourseBundle bund : BundleCatalog) {

                	//Add File
                    writer.write(bund.bundleToFile());

                    //New Line
                    writer.write(System.lineSeparator());
                }
                
                writer.close();
            }

            System.out.println(
                    "Bundles saved successfully."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error saving Bundles."
            );

            e.printStackTrace();
        }
    }
    



	public static ArrayList<CourseBundle> getBundleCatalog()
	{
		return BundleCatalog;
	}

}
