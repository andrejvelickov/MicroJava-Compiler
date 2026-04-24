package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.ActPars;
import rs.ac.bg.etf.pp1.ast.ActParsListBegin;
import rs.ac.bg.etf.pp1.ast.ActParsList_e;
import rs.ac.bg.etf.pp1.ast.ActParsList_ne;
import rs.ac.bg.etf.pp1.ast.VisitorAdaptor;
import rs.etf.pp1.symboltable.concepts.Struct;

public class ActParsTraverse extends VisitorAdaptor {

	List<Struct> finalActParsList = new ArrayList<>();
	
	Stack<List<Struct>> ActParsList = new Stack<>();
	
	@Override
	public void visit(ActParsListBegin aplb)
	{
		ActParsList.push(new ArrayList<>());
	}
	
	@Override
	public void visit(ActPars ap)
	{
		ActParsList.peek().add(ap.getExpr().struct);
	}
	
	@Override
	public void visit(ActParsList_ne apl)
	{
		finalActParsList = ActParsList.pop();
	}
	
	@Override
	public void visit(ActParsList_e apl)
	{
		finalActParsList = ActParsList.pop();
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
}
