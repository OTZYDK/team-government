import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/*
RECEPT FORMAT


DESCRIPION
	amount - item - price
		x% off -x.yz$
		dollar off -x.yz$
	amount - item - price
		x% off -x.yz$
		dollar off -x.yz$
	amount - item - price
		x% off -x.yz$
		dollar off -x.yz$

DISCOUNT (if any)
	discount description
		item name - discount effects
		item name - discount effects
		
	discount description
		item name - discount effects
		item name - discount effects
		

TOTAL TAX: 
DISCOUNT SAVINGS: 
TOTAL PRICE:

PROVIDED CASH:
CHANGE: 






first get list of all Sales applied to receipt items
then

*/

public class Receipt {
	
	//Demo Multi buy object to apply, for pencils
	private static MultiBuyDiscount pencilMulti = new MultiBuyDiscount(8, 2, "Dollar off for every 2 packs of pencils", 1.00);

	//---------PROVIDED FIELDS / REQUIRED ARGUMENTS
	//ReceiptItems - List of CartItems the Receipt is based on
	private ArrayList<CartItem> ReceiptItems = new ArrayList<CartItem>(); 
	
	//Payment - Cash Payment provided by Customer
	private double Payment;
	//private String PaymentMethod = "Cash";
	
	private Payment PaymentMethod = new Payment();
	
	//---------GENERATED FIELDS
	//List of All Sales in ReceiptItems (with no duplicates)
	private ArrayList<Sale> ItemSales = new ArrayList<Sale>(); 
	
	//Area Headers
	final public String DescHead = "ITEMS";
	final public String SaveHead = "DISCOUNTS";
	final public String PriceHead = "PRICING";
	
	//Description - Two Dimensional ArrayList holding description text values for all receipt items
	private ArrayList<ArrayList<String>> Description = new ArrayList<ArrayList<String>>();
	
	//Discounts - Two Dimensional ArrayList containing String data for each Discounts values
	private ArrayList<ArrayList<String>> Discounts = new ArrayList<ArrayList<String>>();
	
	//Price Values
	private double Total_Tax;
	private double Total_Savings;
	
	//Total Before Tax and other values
	private double subTotal;
	
	//All Costs Combined
	private double Total;
		
	//Change if Applicable
	private double Change;
	
	//Save vality as Variable
	private boolean purchaseValid = false;
	
	//Time of purchase	
	//Format
	static final DateTimeFormatter BOOKING_FORMAT = DateTimeFormatter.ofPattern("hh:mm:ss a");
	
	//String
	private String DateTime = String.format("%s | %s",LocalDate.now(), LocalTime.now().format(BOOKING_FORMAT));
	
	private LocalDate date = LocalDate.now();
	private LocalTime time = LocalTime.now();
	
	//Student + Staff Discount rates
	//private Double studentDiscount = 10.0;
	
	
	//Student Discount
	//private Sale studentDiscount = Sale.getStudentDiscount();
	//private Sale staffDiscount = Sale.getStaffDiscount();
	
	private Boolean studentDiscountValid = false;
	private Boolean staffDiscountValid = false;
	
	//Quick Setter
	private void setDateTime() 
	{
		date = LocalDate.now();
		time = LocalTime.now();
		
		DateTime = String.format("%s | %s",date, time.format(BOOKING_FORMAT));
		
	}
	
	
	
	
	//update both together
	
	//---------CONSTRUCTOR
	public Receipt(ArrayList<CartItem> source, double payment) 
	{
		//Update Time
		setDateTime();
		
		ReceiptItems = buildReceiptItems(source);
		
		buildDescription();
		setItemSales();
		buildDiscounts();
		setPriceValues();
		
		//Set Payment method to cash
		PaymentMethod.payCash(Total, payment);
		
		setPaymentValues((double)PaymentMethod.getAmountPaidCents()/100);
		
		//printReceipt();
	}
	
	public Receipt(ArrayList<CartItem> source, double payment, Boolean stnt, Boolean staff) 
	{
		//Update Time
		setDateTime();
		
		setStudentDiscount(stnt);
		setStaffDiscount(staff);
		
		ReceiptItems = buildReceiptItems(source);
		
		buildDescription();
		setItemSales();
		buildDiscounts();
		setPriceValues();
		
		//Set Payment method to cash
		PaymentMethod.payCash(Total, payment);
		
		setPaymentValues((double)PaymentMethod.getAmountPaidCents()/100);
		
		//printReceipt();
	}
	
	public Receipt(ArrayList<CartItem> source, String paymethod) 
	{
		//Update Time
		setDateTime();
		
		ReceiptItems = buildReceiptItems(source);
		
		buildDescription();
		setItemSales();
		buildDiscounts();
		setPriceValues();
		
		PaymentMethod.payCredit(Total, paymethod);
		
		//Set Payment values with amount paid via credit
		setPaymentValues((double)PaymentMethod.getAmountPaidCents()/100);
		
		
		//printReceipt();
	}
	
	public Receipt(ArrayList<CartItem> source, String paymethod, Boolean stnt, Boolean staff) 
	{
		//Update Time
		setDateTime();
		
		setStudentDiscount(stnt);
		setStaffDiscount(staff);
		
		ReceiptItems = buildReceiptItems(source);
		
		buildDescription();
		setItemSales();
		buildDiscounts();
		setPriceValues();
		
		PaymentMethod.payCredit(Total, paymethod);
		
		//Set Payment values with amount paid via credit
		setPaymentValues((double)PaymentMethod.getAmountPaidCents()/100);
		
		
		//printReceipt();
	}
	
	//---------INTERNAL SETTERS
	//--->BUILD RECEIPT ITEMS, ACCEPTS LIST OF CART ITEMS AS SOURCE
	private ArrayList<CartItem> buildReceiptItems(ArrayList<CartItem> source) 
	{
		ArrayList<CartItem> temp = new ArrayList<CartItem>(); 
		
		//Verify that each item in source list exists
		for (CartItem i :source) 
		{
			//If item exists, add it to our list
			if (ItemCatalog.getByID(i.item.ID) != null)
			{
				temp.add(i);
			}
		}
		
		return temp;
		
		
	}
	
	//--->BUILD DESCRIPTION, build or return valid list of text for description area
	//Builds from internal values and directly updates internal values
	private void buildDescription()
	{Description = buildDescription(ReceiptItems);}
	//Builds from argument and returns valid list
	private ArrayList<ArrayList<String>> buildDescription(ArrayList<CartItem> args)
	{
		ArrayList<ArrayList<String>> temp = new ArrayList<ArrayList<String>>();
		
		for (CartItem i: args)
		{	
			ArrayList<String> get = i.getTab();
			temp.add(get);
		}
		
		return temp;
	}
	
	//--->SET ITEM SALES, sets or returns valid list of (unique, non-duplicating) sales objects 
	//Builds from internal values and directly updates internal values
	private void setItemSales() 
	{ItemSales = setItemSales(ReceiptItems);}
	//Builds from argument and returns valid list
	private ArrayList<Sale> setItemSales(ArrayList<CartItem> args) 
	{
		//Create temporary list
		ArrayList<Sale> temp = new ArrayList<Sale>(); 
		
		//for every item in our list
		for (CartItem i: args)
		{
			//If there are no sales, ignore it
			if (i.getSales().isEmpty())
			{continue;}
			else
			{
				//check every sale in its list and add it to our own
				for (Sale z: i.getSales())
				{
					//if a sale is valid
					if (z.getValid())
					{
						//check to see if the sale is already in our list
						if (!temp.contains(z)) 
						{
							//if a sale is not already in the list
							temp.add(z);
						}
					}
				}

			}
		}
		
		return temp;
	}

	//--->BUILD DISCOUNTS, sets or returns valid list of text for discount area
	//Defaults to internal variables
	private void buildDiscounts() 
	{Discounts = buildDiscounts(ItemSales);}
	
	//Returns list from provided arguments
	private ArrayList<ArrayList<String>> buildDiscounts(ArrayList<Sale> args) 
	{	
		//Empty Array list of Strings
		//ArrayList<String> temp = new ArrayList<String>(); 
		ArrayList<ArrayList<String>> temp = new ArrayList<ArrayList<String>>();
		
		
		//Add summary line for every sale
		for (Sale i: args)
		{
			ArrayList<String> get = i.getSummaryList();
			temp.add(get);
			
			
		}
		
		//Check for Student discount and Staff Discount
		if (studentDiscountValid) 
		{
			ArrayList<String> get = Sale.getStudentDiscount().getSummaryList();
			temp.add(get);
		}
		
		if (staffDiscountValid)
		{
			ArrayList<String> get = Sale.getStaffDiscount().getSummaryList();
			temp.add(get);
		}
		
		for (CartItem e: ReceiptItems)
		{
			if (pencilMulti.applyCondition(e) > 0)
			{
				temp.add(pencilMulti.getSale().getSummaryList());

				
			}
			
		}

		
		//return list
		return temp;
	}
	
	//--->SET PRICE AREA VALUES, sets internal price values based on internal data or provided list
	//Builds from internal values and directly updates internal values
	private void setPriceValues() 
	{setPriceValues(ReceiptItems);}
	//Builds from provided values and directly updates internal values
	private void setPriceValues(ArrayList<CartItem> args) 
	{
		//Combined Tax amounts and Discount amounts
		double _Total_Tax = 0;
		double _Total_Savings = 0;
		
		//Total Before Tax and other values
		double _subTotal = 0;
		
		//All Costs Combined
		double _Total = 0;
		
		//Student Discount and Staff discount, calculated relative to checkout prices
		double StdntOff = 0;
		double StaffOff = 0;
		
		//Combine Values
		for (CartItem i: args)
		{
			
			
			//Add Tax multiplied by unit amount
			_Total_Tax += i.getTaxAmount() * i.getUnitAmount();

			//Add Savings multiplied by unit amount
			_Total_Savings += (i.getPercentOff() + i.getDiscountDollar()) * i.getUnitAmount() + pencilMulti.applyCondition(i);
			
			_subTotal += i.unit_price * i.getUnitAmount();
			
			_Total += i.getAdjustedPrice() * i.getUnitAmount();
		}
		
		
		if (studentDiscountValid)
		{
			//Get percent off
			StdntOff = Sale.getStudentDiscount().getDiscount().calcPercentOff(_subTotal);
			
			//Add to savings
			_Total_Savings += StdntOff;
			
			//Apply to Total
			if (_Total - StdntOff > 0) 
			{_Total -= StdntOff;}
			
		}
		if (staffDiscountValid)
		{
			StaffOff = Sale.getStaffDiscount().getDiscount().calcPercentOff(_subTotal);
			
			//Add to savings
			_Total_Savings += StaffOff;
			
			//Apply to Total
			if (_Total - StaffOff > 0) 
			{_Total -= StaffOff;}
		}
		
		
		//Set Internal Values
		Total_Tax = util.priceFormat(_Total_Tax);
		Total_Savings = util.priceFormat(_Total_Savings);
		
		subTotal = util.priceFormat(_subTotal);
		Total = util.priceFormat(_Total);
	}
	
	//--->SET STUDENT AND STAFF DISCOUNT
	private void setStudentDiscount(Boolean arg)
	{
		studentDiscountValid = arg;
	}
	
	private void setStaffDiscount(Boolean arg)
	{
		staffDiscountValid = arg;
	}
	
	//--->SET (CALCULATE) TRANSACTION VALUES
	//Function public so it can be updated
	public void setPaymentValues(double arg_payment) 
	{
		//Update Time
		setDateTime();
		
		//Update purchase validity
		purchaseValid = transactionValid(arg_payment);
		
		
		
		if (purchaseValid) 
		{
			this.Payment = util.priceFormat(arg_payment);
			Change = util.priceFormat(Payment - Total);
		}
		else
		{
			this.Payment = 0;
			Change = -Total;
		}
		
		
	}

	
	//---------GETTERS
	//---> checks to see if payment is enough to purchase, returns false if it isnt
	private Boolean transactionValid(double arg_payment) 
	{
		//Update Time
		setDateTime();
		
		//Check to see if we have inventory levels required
		for (CartItem i : ReceiptItems)
		{
			int baseInvent = i.item.Supply;
			int takeInven = i.getUnitAmount();
			
			if (baseInvent - takeInven <= 0)
			{
				System.out.println("PURCHASE INVALID, Stock of Item " + i.item.Description + ": " + baseInvent + " too low for purchase of " + takeInven + " units");
				return false;
			}
			
		}
			
		if (arg_payment >= Total) {return true;} else {return false;}
	}
	
	//---> GET PAYMENT METHOD
	public String getPaymentMethod() 
	{
		String result = PaymentMethod.getMethodString();
		return result;
	}
	
	
	//--->SECTIONS AS FORMATTED STRING LISTS
	//ITEMS DESCRIPTION SECTION
	public ArrayList<String> getItemSection()
	{
		ArrayList<String> build = new ArrayList<String>();
		
		//For Each list of values
		for (ArrayList<String> i: Description)
		{
			//Main Line
			String amnt = i.get(0);
			String desc = i.get(1);
			String price = i.get(2);
			
			build.add(String.format("%s %s: %s$", amnt, desc, price ));
			
			//Optional Data
			if (i.size() >= 4)
			{
				String rate = i.get(3);
				if (rate != "") {build.add("	-" + rate);}
			}
			
			if (i.size() >= 5)
			{
				String dol = i.get(4);
				if (dol != "") {build.add("	-" + dol);}
			}
		}
		
		return build;
	}
	
	//DISCOUNT SECTION
	public ArrayList<String> getDiscountSection()
	{
		ArrayList<String> build = new ArrayList<String>();
		
		//For Each list of values
		for (ArrayList<String> i: Discounts)
		{
			//Main Line
			String id = i.get(0);
			String desc = i.get(1);
			

			
			build.add(String.format("%s. %s", id, desc));
			
			//Optional Data
			//String rate = i.get(2);
			//String dol = i.get(3);
			
			
			//Optional Data
			if (i.size() > 2)
			{
				String rate = i.get(2);
				
				if (id.equals("-1") || id.equals("-2"))
				{
					if (rate != "") {build.add("	" + rate + " Off Total");}
				}
				else
				{
					if (rate != "") {build.add("	" + rate + " Off");}
				}
				
				
			}
			
			if (i.size() > 3)
			{
				String dol = i.get(3);
				if (dol != "") {build.add("	" + dol + " Off");}
			}
			
		}

		
		return build;
	}
		
	//PRICING SECTION
	public ArrayList<String> getPricingSection()
	{
		ArrayList<String> build = new ArrayList<String>();
		
		//Add All values with preceeding text
		build.add("Tax: " + Total_Tax + "$");
		build.add("Savings: " + Total_Savings + "$");
		build.add("Subtotal: " + subTotal + "$");
		build.add("Total: " + Total + "$");
		build.add(getPaymentMethod() + ": " + util.priceFormat(Payment) + "$");
		build.add("CHANGE: " + util.priceFormat(Change)  + "$");
		
		return build;
	}


	//--->ITEM LIST
	public ArrayList<CartItem> getReceiptItems()
	{
		return ReceiptItems;
	}
	
	//--->SECTIONS AS DATA FOR DIRECT PULLING
	//ITEM DESCRIPTION MULTI DIMENSIONAL ARRAY LIST
	public ArrayList<ArrayList<String>> getItemData() {return Description;}
	
	//ITEM DESCRIPTION MULTI DIMENSIONAL ARRAY LIST
	public ArrayList<ArrayList<String>> getDiscountData() {return Discounts;}
	
	//PRICING VALUES
	public Boolean getValid() {return purchaseValid;}
	

	
	
	public String getTotalTax() {return Double.toString(util.priceFormat(Total_Tax));}
	public String getTotalSavings() {return Double.toString(util.priceFormat(Total_Savings));}
	public String getSubTotal() {return Double.toString(util.priceFormat(subTotal));}
	public String getTotal() {return Double.toString(util.priceFormat(Total));}
	public String getPayment() {return Double.toString(util.priceFormat(Payment));}
	public String getChange() {return Double.toString(util.priceFormat(Change));}
	public String getPaymentMessage() {return PaymentMethod.getMessage();}
	public String getDateTime() {return DateTime;}
	public String getRawDateTime() {return String.format("%s_%s", date, time);}
	
	
	//---------PRINTERS
	public void printReceipt() 
	{
		if (purchaseValid)
		{
			//Date and Time
			System.out.println("\n" + DateTime);
			
			//Items Description Head
			System.out.println("\n" + DescHead);
			
			for (String i : getItemSection())
			{System.out.println(i);}
			
			//Savings Description Head
			System.out.println("\n" + SaveHead);
			
			for (String i : getDiscountSection())
			{System.out.println(i);}
			
			//Pricing Area Head + Fields
			System.out.println("\n" + PriceHead);

			for (String i : getPricingSection())
			{System.out.println(i);}
		}
		else 
		{
			//print invalid receipt
			System.out.println("PURCHASE INVALID");
		}
		
		

		
	}
	
	public ArrayList<String> stringReceipt() 
	{
		ArrayList<String> retArr = new ArrayList<String>();
		
		if (purchaseValid)
		{
			//Date and Time
			retArr.add("\n" + DateTime);
			
			//Items Description Head
			retArr.add("\n" + DescHead);
			
			for (String i : getItemSection())
			{retArr.add(i);}
			
			//Savings Description Head
			retArr.add("\n" + SaveHead);
			
			for (String i : getDiscountSection())
			{retArr.add(i);}
			
			//Pricing Area Head + Fields
			retArr.add("\n" + PriceHead);

			for (String i : getPricingSection())
			{retArr.add(i);}
			
			return retArr;
		}
		else
		{
			//Date and Time
			retArr.add("\n" + DateTime);
			retArr.add("PURCHASE INVALID");
			
			return retArr;
		}

	}
	
	public static void printReceiptCondensedHead() 
	{
		System.out.printf("\nTAX | SAVINGS | SUBTOTAL | CASH | TOTAL | CHANGE");
	}
	
	public void printReceiptCondensed() 
	{
		
		
		System.out.printf("\n%s | %s | %s | %s | %s | %s", 
				util.priceFormatString(Total_Tax), 
				util.priceFormatString(Total_Savings), 
				util.priceFormatString(subTotal), 
				util.priceFormatString(Payment), 
				util.priceFormatString(Total), 
				util.priceFormatString(Change));
	}
	
}
