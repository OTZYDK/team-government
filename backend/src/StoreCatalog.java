import java.util.ArrayList;



/*

STORE CATALOG

This is the main interface you should use to pull CartItems 


IMPLEMENT IMPORTANT FEATURES FROM CSVHANDLER HERE

*/



public final class StoreCatalog {

	//---------VARIABLES
	private static ArrayList<CartItem> StoreCatalog = new ArrayList<CartItem>(); 
	
	static private Boolean printEnabled = false;
	
	
	//---------INITIALZIE STORE
	public static void init() {
		ItemCatalog.init();
		SalesCatalog.init();
		
		//Build StoreCatalog list
		for (CatalogItem i: ItemCatalog.ItemCatalog) {
			
			//Pull any sales this Item is included in
			ArrayList<Sale> build = SalesCatalog.getSalesByID(i.ID);	
			StoreCatalog.add(new CartItem(i,build));
		}
		
	}
	
	
	//---------QUERY
	//--->Search StoreCatalog for Item
	public static ArrayList<CartItem> SearchStore(String arg_query)
	{
		ArrayList<CatalogItem> tempcat = ItemCatalog.EnterQuery(arg_query);
		ArrayList<CartItem> returnlist = new ArrayList<CartItem>(); 
		
		
		for (CatalogItem i : tempcat)
		{
			if (getCartFromCat(i) != null)
			{
				returnlist.add(getCartFromCat(i));
			}
		}
		printItemSalesData(returnlist) ;
		return returnlist;
		
	}
	
	//--->Search SaleCatalog for Sale
	public static ArrayList<Sale> SearchSales(String arg_query) 
	{
		return SalesCatalog.EnterQuery(arg_query);
	}
	
	//--->Search ItemCatalog for Item
	public static ArrayList<CatalogItem> SearchItems(String arg_query) 
	{
		return ItemCatalog.EnterQuery(arg_query);
	}
	
	
	//---------FUNCTIONS
	//--->FIND CART ITEM FROM CATALOG ITEM
	public static CartItem getCartFromCat(CatalogItem arg)
	{		
		for (CartItem i : StoreCatalog)
		{
			if (i.item.ID == arg.ID) {return i;}
		}
		return null;
	}

	
	//---------SETTERS
	//--->Accepts Store Receipt and adds it to ledger

	
	
	
	//--->Purchases Current Cart, will not puchase if it is invalid
	public static String purchaseCart(double payment) 
	{
		
		if (StoreCart.getTransaction(payment) != null)
		{
			//Save Message from Purchase
			String returnval = StoreCart.getTransaction(payment).getPaymentMessage();

			//Call Purchase
			InventoryManager.Purchase(payment);
			
			return returnval;
		}
		else
		{
			return "ERROR, INVALID PURCHASE";
		}
		

	}
	
	
	
	public static String purchaseCart(String credit) 
	{
		if (StoreCart.getTransaction(credit) != null)
		{
			//Save Message from Purchase
			String returnval = StoreCart.getTransaction(credit).getPaymentMessage();
			
			//Call Purchase
			InventoryManager.Purchase(credit);
			
			return returnval;
		}
		else
		{
			return "ERROR, INVALID PURCHASE";
		}

	}
	
	
	
	//---------GETTERS
	//---> Get Store Catalog
	public static ArrayList<CartItem> getStore() 
	{
		return StoreCatalog;
	}
	
	//---> Get Purchase Ledger
//	public static ArrayList<Receipt> getPurchaseLedger()
//	{
//		return InventoryManager.getPurchaseLedger();
//	}
	
	//---> Get Store Item by ID
	public static CartItem getByID(int ID) 
	{	
		for (CartItem i : StoreCatalog)
		{
			if (i.item.ID == ID)
			{
				return i;
			}
		}
		
		System.out.println("ERROR, does not exist");
		return null;
	}
	
	
	
	
	//---------PRINTERS
	//PRINT
	public static void printAllItemSalesData() 
	{for (CartItem i: StoreCatalog) {i.printSales();}}
	
	public static void printItemSalesData(ArrayList<CartItem> args) 
	{for (CartItem i: args) {i.printSales();}}
	
	public static void printPurchaseLedger() 
	{
		util.printReceiptCondensedHead();
		
		for (String[] i : InventoryManager.getPurchaseLedger())
		{
			//i.printReceipt();
			String line = String.format("%s	%s", i[0],i[1]);
			
			System.out.println(line);
		}
	}
	
}
