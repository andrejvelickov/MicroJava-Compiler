package rs.ac.bg.etf.pp1;

import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

	private int MainPc;
	
	public int getMainPc()
	{
		return MainPc;
	}
	
	@Override
	public void visit(MethodDeclName_t mn)
	{	
		mn.obj.setAdr(Code.pc);
		
		Code.put(Code.enter);
		Code.put(mn.obj.getLevel());
		Code.put(mn.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(MethodDeclName_v mn)
	{
		mn.obj.setAdr(Code.pc);
		
		if(mn.getI1().equalsIgnoreCase("main"))
		{
			this.MainPc = Code.pc;
		}

		Code.put(Code.enter);
		Code.put(mn.obj.getLevel());
		Code.put(mn.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(MethodDecl md)
	{
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(SingleStatement_print1 mp)
	{	
		Code.loadConst(0);
		
		if(mp.getExpr().struct.equals(Tab.charType))
		{
			Code.put(Code.bprint);
		}
		
		else
		{
			Code.put(Code.print);
		}
	}
	
	@Override
	public void visit(UFactor_n uf)
	{
		Code.loadConst(uf.getN1());
	}
	
	@Override
	public void visit(UFactor_c uf)
	{
		Code.loadConst(uf.getC1());
	}
	
	@Override
	public void visit(UFactor_b uf)
	{
		Code.loadConst(uf.getB1());
	}
	
	@Override
	public void visit(AddopTermList_a atl)
	{
		if(atl.getAddop() instanceof Addop_p)
		{
			Code.put(Code.add);
		}
		
		else
		{
			Code.put(Code.sub);
		}
	}
	
	@Override
	public void visit(MulopFactor_mf mf)
	{
		if(mf.getMulop() instanceof Mulop_m)
		{
			Code.put(Code.mul);
		}
		
		else if(mf.getMulop() instanceof Mulop_d)
		{
			Code.put(Code.div);
		}
		
		else
		{
			Code.put(Code.rem);
		}
	}
	
	@Override
	public void visit(UFactor_dv uf)
	{
		Obj obj = uf.getDesignator().obj;
		
	    if (obj.getKind() == Obj.Fld && "length".equals(obj.getName())) 
	    {
	        return; 
	    }
	    
	    Code.load(obj);
	}
	
	@Override
	public void visit(DesignatorName dn)
	{
		 if (dn.obj.getType().getKind() == Struct.Array) 
		 	{
		        Code.load(dn.obj);
		    }
	}
	
	@Override
	public void visit(DesignatorStatement_expr dse)
	{
		Code.store(dse.getDesignator().obj);
	}
	
	@Override
	public void visit(Factor fac)
	{
		if(fac.getUnary() instanceof Unary_m)
		{
			Code.put(Code.neg);
		}
	}

	@Override
	public void visit(UFactor_nte uf)
	{
		Code.put(Code.newarray);
		
		if(uf.getType().struct.equals(Tab.charType))
		{
			Code.put(0);
		}
		
		else
		{
			Code.put(1);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_inc ds)
	{
		if(ds.getDesignator().obj.getKind() == Obj.Elem)
		{
			Code.put(Code.dup2);
		}
		
		Code.load(ds.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(ds.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_dec ds)
	{
		if(ds.getDesignator().obj.getKind() == Obj.Elem)
		{
			Code.put(Code.dup2);
		}
			
		Code.load(ds.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(ds.getDesignator().obj);
	}
	
	@Override
	public void visit(SingleStatement_return1 mr)
	{
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(SingleStatement_return2 mr)
	{
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(SingleStatement_read mr)
	{
		if(mr.getDesignator().obj.getType().equals(Tab.charType))
		{
			Code.put(Code.bread);
		}
		
		else
		{
			Code.put(Code.read);
		}
		
		Code.store(mr.getDesignator().obj);
	}
	
	@Override
	public void visit(SingleStatement_print2 mp)
	{	
		Code.loadConst(mp.getN2()); 
		
		if(mp.getExpr().struct.equals(Tab.charType))
		{
			Code.put(Code.bprint);
		}
		
		else
		{
			Code.put(Code.print);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_ap ds)
	{
		Obj methObj = ds.getDesignator().obj;
	    
	    if ("chr".equals(methObj.getName()) || "ord".equals(methObj.getName()) || "len".equals(methObj.getName()))
	    {
	        Code.put(Code.pop);
	        return;
	    }
	    
		int offset = methObj.getAdr() - Code.pc;
		
		Code.put(Code.call);
		Code.put2(offset);
		
		if(methObj.getType() != Tab.noType)
		{
			Code.put(Code.pop);
		}
	}
	
	@Override
	public void visit(UFactor_d uf)
	{
		Obj methObj = uf.getDesignator().obj;
	    
	    if ("chr".equals(methObj.getName()) || "ord".equals(methObj.getName())) 
	    {
	        return;
	    }
	    
	    if ("len".equals(methObj.getName()))
	    {
	        Code.put(Code.arraylength);
	        return;
	    }
	    
		int offset = methObj.getAdr() - Code.pc;
		
		Code.put(Code.call);
		Code.put2(offset);
	}
	
	@Override
	public void visit(Designator_length des) 
	{
	    Code.put(Code.arraylength);
	}
	
	
	private Stack<Integer> skipCondFact = new Stack<>();
	private Stack<Integer> skipCondition = new Stack<>();
	private Stack<Integer> skipThen = new Stack<>();;
	private Stack<Integer> skipElse = new Stack<>();;;

	
	private int returnRelOp(Relop relop) {
		if(relop instanceof Relop_e)
			return Code.eq;
		else if(relop instanceof Relop_ne)
			return Code.ne;
		else if(relop instanceof Relop_l)
			return Code.lt;
		else if(relop instanceof Relop_le)
			return Code.le;
		else if(relop instanceof Relop_g)
			return Code.gt;
		else if(relop instanceof Relop_ge)
			return Code.ge;
		else
			return 0;
	}
	
	@Override
	public void visit(CondFact_a cf)
	{
		Code.loadConst(0);
		Code.putFalseJump(Code.ne, 0);
		skipCondFact.push(Code.pc - 2);
	}
	
	@Override
	public void visit(CondFact_ara cf)
	{
		Code.putFalseJump(returnRelOp(cf.getRelop()), 0);
		skipCondFact.push(Code.pc - 2);
	}
	
	@Override
	public void visit(CondTerm ct)
	{
		Code.putJump(0);
		skipCondition.push(Code.pc - 2);
		
		while(!skipCondFact.empty())
		{
			Code.fixup(skipCondFact.pop());
		}
		
	}
	
	@Override
	public void visit(Condition c)
	{
		Code.putJump(0);
		skipThen.push(Code.pc - 2);
		
		while(!skipCondition.empty())
		{
			Code.fixup(skipCondition.pop());
		}		
	}
	
	@Override
	public void visit(ElseStmt_no es)
	{
		Code.fixup(skipThen.pop());
	}
	
	@Override
	public void visit(Else e)
	{
		Code.putJump(0);
		skipElse.add(Code.pc - 2);
		Code.fixup(skipThen.pop());
	}
	
	@Override
	public void visit(ElseStmt_yes es)
	{
		Code.fixup(skipElse.pop());
	}
	

    // ==========================================
    // 1. TERNARNI OPERATOR (? :)
    // ==========================================
    private Stack<Integer> ternaryFalseJumps = new Stack<>();
    private Stack<Integer> ternaryEndJumps = new Stack<>();

    @Override
    public void visit(TernaryQuestion tq) {
        // Tvoj Condition ostavlja FALSE jump unutar skipThen steka! Njega hvatamo.
        ternaryFalseJumps.push(skipThen.pop());
    }

    @Override
    public void visit(TernaryColon tc) {
        Code.putJump(0);
        ternaryEndJumps.push(Code.pc - 2);
        // Expr1 je gotov. Sada krpimo false skok da sleti na Expr2.
        Code.fixup(ternaryFalseJumps.pop());
    }

    @Override
    public void visit(Expr_condition ec) {
        Code.fixup(ternaryEndJumps.pop());
    }


    // ==========================================
    // 2. FOR PETLJA (i Break / Continue)
    // ==========================================
    private Stack<Integer> forLoopStartAddrs = new Stack<>();
    private Stack<Integer> forUpdateStartAddrs = new Stack<>();
    private Stack<Integer> forConditionFixups = new Stack<>();
    private Stack<Stack<Integer>> breakJumps = new Stack<>(); 
    private Stack<Integer> continueAddrs = new Stack<>(); 
    
    @Override
    public void visit(ForNonTerm fnt) {
        breakJumps.push(new Stack<>());
    }

    @Override
    public void visit(ForLoopStart fls) {
        forLoopStartAddrs.push(Code.pc);
    }

    @Override
    public void visit(ConditionOpt_ne co) {
        // Ako for ima Condition, lažan skok za izlaz iz petlje se nalazi na vrhu skipThen!
        forConditionFixups.push(skipThen.pop());
    }

    @Override
    public void visit(ConditionOpt_e co) {
        // For nema uslov, stavljamo -1 indikator
        forConditionFixups.push(-1);
    }

    @Override
    public void visit(ForConditionDummy fcd) {
        // Preskačemo Update deo direktno na Body!
        Code.putJump(0);
        forUpdateStartAddrs.push(Code.pc - 2); 
        continueAddrs.push(Code.pc); // Update počinje ovde
    }

    @Override
    public void visit(ForUpdateDummy fud) {
        int loopStart = forLoopStartAddrs.pop();
        Code.putJump(loopStart); // Nakon update-a, vrati se na uslov
        
        Code.fixup(forUpdateStartAddrs.pop()); // Krpimo skok pre update-a da sleti ovde na telo
        forLoopStartAddrs.push(loopStart); 
    }

    @Override
    public void visit(SingleStatement_for sf) {
        Code.putJump(continueAddrs.pop()); 
        forLoopStartAddrs.pop();

        int falseJump = forConditionFixups.pop();
        if (falseJump != -1) Code.fixup(falseJump);

        Stack<Integer> currentLoopBreaks = breakJumps.pop();
        while (!currentLoopBreaks.isEmpty()) {
            Code.fixup(currentLoopBreaks.pop());
        }
    }

    @Override
    public void visit(SingleStatement_break sb) {
        Code.putJump(0);
        breakJumps.peek().push(Code.pc - 2);
    }

    @Override
    public void visit(SingleStatement_continue sc) {
        Code.putJump(continueAddrs.peek()); 
    }

    // ==========================================
    // 3. SWITCH CASE
    // ==========================================
    private Stack<Stack<Integer>> switchNextCaseFixups = new Stack<>();

    @Override
    public void visit(SwitchNonTerm snt) {
        breakJumps.push(new Stack<>()); 
        switchNextCaseFixups.push(new Stack<>());
    }

    @Override
    public void visit(SwitchExprDummy sed) {}

    @Override
    public void visit(CaseCondition cc) {
        boolean isFirst = switchNextCaseFixups.peek().isEmpty();
        int fallThroughJump = 0;
        
        // Ako nije prvi case, on pada iz prethodnog, pa ga preskačemo do Body-a
        if (!isFirst) {
            Code.putJump(0);
            fallThroughJump = Code.pc - 2;
            Code.fixup(switchNextCaseFixups.peek().pop());
        }
        
        // Provera uslova OBAVEZNO PRE Body dela!
        Code.put(Code.dup); 
        Code.loadConst(cc.getN1()); 
        Code.putFalseJump(Code.eq, 0); 
        switchNextCaseFixups.peek().push(Code.pc - 2);
        
        if (!isFirst) {
            Code.fixup(fallThroughJump);
        }
    }

    @Override
    public void visit(SingleStatement_switch sw) {
        if (!switchNextCaseFixups.peek().isEmpty()) {
            Code.fixup(switchNextCaseFixups.peek().pop());
        }
        switchNextCaseFixups.pop();
        Code.put(Code.pop); // Skinemo Expr
        
        Stack<Integer> currentSwitchBreaks = breakJumps.pop();
        while (!currentSwitchBreaks.isEmpty()) {
            Code.fixup(currentSwitchBreaks.pop());
        }
    }

	
	
	
	
	
	
	
	
	
	
}

