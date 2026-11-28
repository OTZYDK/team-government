import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

/*
 * This class manages all affairs related to the inventory
 * It will hold and save the purchase ledger, as well as manage updates related to purchases
 * 
 * 
 * */


public class InventoryManager {

	//Ledger Address
	private static String fileAddress = "data/purchaseledger.csv";
	
	//PURCHASE LEDGER
	//private static ArrayList<Receipt> PurchaseLedger = new ArrayList<Receipt>(); 
	
	
	private static ArrayList<String[]> PurchaseLedger = new ArrayList<String[]>();
	
	//PURCHASE FUNCTION
	
	
	//UPDATE PURCHASE LEDGER
	
	
	//---------SETTERS
	//--->PURCHASE, Verifies validity, saves transaction, updates inventory
	public static Boolean Purchase(double payment) 
	{

		//Verify Purchase - Null if transaction is invalid
		if (StoreCart.getTransaction(payment) != null)
		{
			//Generate purchase Receipt
			Receipt purchase = StoreCart.getTransaction(payment);
			
			//Check to see if we have inventory levels required
			for (CartItem i : purchase.getReceiptItems())
			{
				int baseInvent = i.item.Supply;
				int takeInven = i.getUnitAmount();
				
				if (baseInvent - takeInven <= 0)
				{
					//System.out.println("PURCHASE INVALID, Stock of Item " + i.item.Description + ": " + baseInvent + " too low for purchase of " + takeInven + " units");
					return false;
				}
				
			}
			
			//Save receipt to File
			String[] receiptFile = saveReceiptToFile(purchase);
			
			//Add Receipt address and time to Ledger
			PurchaseLedger.add(receiptFile);
			
			//Update Inventory
			ItemCatalog.updateInvetory(purchase);
			
			//Clear Cart
			StoreCart.emptyCart();
			
			//Return True
			return true;
		}
		else {return false;}

	}
	
	public static Boolean Purchase(String credit) 
	{

		//Verify Purchase - Null if transaction is invalid
		if (StoreCart.getTransaction(credit) != null)
		{
			//Save purchase Receipt
			Receipt purchase = StoreCart.getTransaction(credit);
			
			//Save receipt to File
			String[] receiptFile = saveReceiptToFile(purchase);
			
			//Add Receipt address and time to Ledger
			PurchaseLedger.add(receiptFile);
			
			//Update Inventory
			ItemCatalog.updateInvetory(purchase);
			
			//Clear Cart
			StoreCart.emptyCart();
			
			//Return True
			return true;
		}
		else {return false;}

	}
	
	
	private static String[] saveReceiptToFile(Receipt input) 
	{
		
		//Empty String
		String buildHash = "";
		
		//Generate File Name Hash
		for (int l = 0; l < 6; l++) {buildHash += new Random().nextInt(10);}
	
		//Compile File Name
		String fileName = String.format("%s.txt",buildHash);
		
		//New File Address
		String fileAddy = String.format("backend\\src\\data\\transactions\\%s", fileName);
		
		
	       try {
	    	   
	    	   //Save Receipt contents
	            ArrayList<String> fileLines = input.stringReceipt();

	            try (FileWriter writer = new FileWriter(fileAddy)) {

	                for (String line : fileLines) {

	                	//Add File
	                    writer.write(line);

	                    //New Line
	                    writer.write(System.lineSeparator());
	                }
	                
	                writer.close();
	            }

	            System.out.println(
	                    "Receipt saved successfully."
	            );
	            
	            //Make simply array holding file address + name and the time
	            String[] ret = {fileAddy, input.getDateTime()};
	            
	            return ret;

	        } catch (IOException e) {

	            System.out.println(
	                    "Error saving Receipt."
	            );
	            
	            e.printStackTrace();
	            
	            String[] ret = {"error", "did not save"};
	            
	            return ret;
	            
	        }
	}
	
	//GET INVENTORY LEVEL FOR ITEM

	
	//---------GETTERS
	//---> Get Purchase Ledger
	public static ArrayList<String[]> getPurchaseLedger()
	{
		return PurchaseLedger;
		//return PurchaseLedger.Arrays.asList();
	}
	
	//---> Get the stock or inventory of an item based on its ID
	public static Integer getInventoryByID(int ID) 
	{
		return StoreCatalog.getByID(ID).item.Supply;
	}
}
