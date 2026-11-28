import java.util.ArrayList;

public class MultiBuyDiscount {
	
	//All IDs this applies to
	private ArrayList<Integer> MemberIDs = new ArrayList<Integer>();
	
	//Amount required to trigger discount
	int amountThreshold = -1;
	
	//Description
	String desc = "";
	
	//Discount
	Discount fx;
	
	public MultiBuyDiscount (int ID, int thresh, String desc, double dollarOff) 
	{
		MemberIDs.add(ID);
		if (thresh > 1) {amountThreshold = thresh;}
		this.desc = desc;
		
		fx = new Discount("","",""+dollarOff);
		
	}
	
	public Double applyCondition(CartItem argItem) 
	{
		Double amntOff = 0.0;
		
		
		if (MemberIDs.contains(argItem.item.ID) && argItem.getUnitAmount() >= amountThreshold && amountThreshold > 1)
		{
			//double applyRate = 0;
			
			//for as many times as amount threshold fits in
			for (int i = 0; i < argItem.getUnitAmount(); i += amountThreshold)
			{
				amntOff += fx.getDollarOff(0);
			}
			
			return amntOff;
		}
		else
		{
			return -1.;
		}
		
		
		
	}
	
	public Sale getSale() 
	{
		return Sale.makeMultiBuy(desc,fx);
	}
	
	public Integer getThreshold() 
	{
		return amountThreshold;
	}
	
	
}
