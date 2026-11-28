import java.util.ArrayList;

public class CourseBundle {

	//Save Course ID
	final int courseID;
	
	//Save Bundle Description
	final String courseDescription;
	
	//List of cart items pulled
	public final ArrayList<CartItem> BundleCart = new ArrayList<CartItem>(); 
	
	//List of item IDs
	public final ArrayList<Integer> BundleIdList = new ArrayList<Integer>(); 
	
	//Accept course number and list of item IDs
	public CourseBundle(int argID, String argDesc, ArrayList<Integer> source) 
	{
		courseID = argID;
		courseDescription = argDesc;
		
		for (int i: source)
		{
			if (StoreCatalog.getByID(i) != null)
			{
				//Add to bundle item list
				BundleCart.add(StoreCatalog.getByID(i));
				
				//Add to bundle ID list
				BundleIdList.add(i);
			}
		}
	}
	
	public CourseBundle(String arg) 
    {
    	//--->INPUTS
    	//File contents
    	String[]content = arg.trim().split(",");
    	
    	//Item list
    	String[]items = content[2].trim().split("-");
    	
    	//--->ARGUMENTS
    	//Course ID
    	int ID = 0;
    	
    	//Description
    	String desc = "";
    	
    	//List of items
    	ArrayList<Integer> itemIDs = new ArrayList<Integer>();
    	
    	//--->TEST AND BUILD
    	//Get ID
    	try {ID = Integer.parseInt(content[0]);} catch (NumberFormatException e) {ID = -1;}
    	
    	//Get Description
    	if (content[1] != "" || content[1] != null) {desc = content[1];}
    	
    	//Get Items
    	for (String i : items)
    	{
    		int temp = -1;
    		
    		//Convert ID to int
    		try {temp = Integer.parseInt(i);} catch (NumberFormatException e) {temp = -1;}
    		
    		//check to see if is in the catalog
    		if (temp != -1 && StoreCatalog.getByID(temp) != null) {itemIDs.add(temp);}
    		
    	}
    	
    	//If no fields are empty
    	if (ID != 0 && ID != -1 && desc != "" && !itemIDs.isEmpty())
    	{
    		courseID = ID;
    		courseDescription = desc;
    		
    		for (int i: itemIDs)
    		{
    			if (StoreCatalog.getByID(i) != null)
    			{
    				//Add to bundle item list
    				BundleCart.add(StoreCatalog.getByID(i));
    				
    				//Add to bundle ID list
    				BundleIdList.add(i);
    			}
    		}
    	}
    	else
    	{
    		courseID = -1;
    		courseDescription = desc;
    	}
    	
    	//System.out.println("INPUT LINE	" + arg);
    	//System.out.println("BUNDLE REPACK	" + bundleToFile());
    	
    	
    }
	
	
	//---------GETTERS
	public String bundleToFile() 
	{
		String idstr = "";
		
		//repack id list
		for (Integer e: BundleIdList)
		{
			idstr += String.format("%s-", e);
		}
		
		String ret = String.format("%s,%s,%s",courseID,courseDescription,idstr);
		
		return ret;
	}
	
	//Check if Item is inside a bundle, either returns course ID or -1
	public int insideBundle(CartItem arg) 
	{
		if (BundleCart.contains(arg)) {return courseID;} else {return -1;}
	}

	public int insideBundle(int argID) 
	{
		if (BundleIdList.contains(argID)) {return courseID;} else {return -1;}
	}
	
	public void printBundle() {
		System.out.println(courseID + " | " + courseDescription + " | ");
		
		for (CartItem i : BundleCart)
		{
			String desc = i.item.Description;
			System.out.println(desc);
		}
	}
	
}
