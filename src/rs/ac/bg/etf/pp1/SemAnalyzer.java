package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;
import rs.etf.pp1.symboltable.concepts.Scope;

public class SemAnalyzer extends VisitorAdaptor {
	
	boolean errorDetected = false;
	Logger log = Logger.getLogger(getClass());
	private Obj currProg;
	private Struct currentType;
	private int constant;
	private Struct boolType = Tab.find("bool").getType();
	private Struct constType;
	private Obj currMeth;
	private Obj mainMethod;
	private Obj currEnum;
	private Set<Integer> enumSet;
	private int enumConst;
	private boolean returnHappened;
	private int forLoopNum = 0;
	private int switchNum = 0;
	private Stack<Set<Integer>> switchCaseStacks = new Stack<>();
	int nVars;
	
	private String printObjNode(Obj objToPrint) 
	{
	    rs.etf.pp1.symboltable.visitors.SymbolTableVisitor stv = new rs.etf.pp1.symboltable.visitors.DumpSymbolTableVisitor();
	    stv.visitObjNode(objToPrint);
	    return stv.getOutput();
	}

	
	private boolean isInt(Struct t) 
	{
	    return t != null && (t.equals(Tab.intType) || t.getKind() == Struct.Enum);
	}

	private boolean isAssignableTo(Struct src, Struct dst) 
	{
	    if (src == null || dst == null) return false;
	    if (src.assignableTo(dst)) return true;
	    if (isInt(src) && isInt(dst)) return true; 
	    return false;
	}

	private boolean isCompatibleWith(Struct s1, Struct s2) 
	{
	    if (s1 == null || s2 == null) return false;
	    if (s1.compatibleWith(s2)) return true;
	    if (isInt(s1) && isInt(s2)) return true;
	    return false;
	}

	
	
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message);  
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	@Override
	public void visit(ProgName progName)
	{
		currProg = Tab.insert(Obj.Prog, progName.getI1(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Program prog)
	{
		nVars = Tab.currentScope.getnVars();
		
		Tab.chainLocalSymbols(currProg);
		Tab.closeScope();
		currProg = null;
		
		if(mainMethod == null || mainMethod.getLevel() > 0)
		{
			report_error("Ne postoji odgovarajuca main metoda", prog);
		}
		
		else if (mainMethod.getType() != Tab.noType) 
		{
		    report_error("Main metoda mora imati povratni tip void", prog);
		}
	}
	
	@Override
	public void visit(Type type)
	{
		Obj obj = Tab.find(type.getI1());
		
		if(obj == Tab.noObj)
		{
			report_error("Dati tip podatka ne postoji", type);	
			type.struct = currentType = Tab.noType;
		}
		
		else if(obj.getKind() != Obj.Type)
		{
			report_error("Dati tip podatka ne predstavlja tip podatka", type);	
			type.struct = currentType = Tab.noType;
		}
		
		else
		{
			type.struct = currentType = obj.getType();
		}
	}
	
	@Override
	public void visit(ConstVal_n con)
	{
		constant = con.getN1();
		constType = Tab.intType;
	}
	
	@Override
	public void visit(ConstVal_c con)
	{
		constant = con.getC1();
		constType = Tab.charType;
	}
	
	@Override
	public void visit(ConstVal_b con)
	{
		constant = con.getB1();
		constType = boolType;
	}
	
	@Override
	public void visit(ConstDecl con)
	{
		Obj obj = Tab.find(con.getI1());
		
		if(obj != Tab.noObj)
		{
			report_error("Konstanta je vec deklarisana", con);
		}
		
		else
		{
			if(isAssignableTo(constType, currentType))
			{
				Obj constObj = Tab.insert(Obj.Con, con.getI1(), currentType);
				constObj.setAdr(constant);
			}
			
			else
			{
				report_error("Konstanta ne moze imati ovu vrednost", con);
			}
		}
	}
	
	@Override
	public void visit(VarDecl_nb var)
	{
		Obj obj = null;
		
		if(currMeth == null)
		{
			obj = Tab.find(var.getI1());
		}
		
		else
		{
			obj = Tab.currentScope.findSymbol(var.getI1());
		}
		
		if(obj == null || obj == Tab.noObj)
		{
			Tab.insert(Obj.Var, var.getI1(), currentType);
		}
		
		else
		{
			report_error("Varijabla je vec deklarisana", var);
		}
	}

	@Override
	public void visit(VarDecl_b var)
	{
		Obj obj = null;
		
		if(currMeth == null)
		{
			obj = Tab.find(var.getI1());
		}
		
		else
		{
			obj = Tab.currentScope.findSymbol(var.getI1());
		}
		
		if(obj == null || obj == Tab.noObj)
		{
			Tab.insert(Obj.Var, var.getI1(), new Struct(Struct.Array, currentType));
		}
		
		else
		{
			report_error("Varijabla je vec deklarisana", var);
		}	
	}
	
	@Override
	public void visit(MethodDeclName_t methodName)
	{	
		if(Tab.currentScope.findSymbol(methodName.getI2()) != null)
		{
			report_error("Metoda sa datim imenom je vec deklarisana", methodName);
		}
		
		methodName.obj =  currMeth = Tab.insert(Obj.Meth, methodName.getI2(), currentType);
		Tab.openScope();
	}
	
	@Override
	public void visit(MethodDeclName_v methodName)
	{
		if(Tab.currentScope.findSymbol(methodName.getI1()) != null)
		{
			report_error("Metoda sa datim imenom je vec deklarisana", methodName);
		}
		
		methodName.obj = currMeth = Tab.insert(Obj.Meth, methodName.getI1(), Tab.noType);
		Tab.openScope();
		
		if(methodName.getI1().equalsIgnoreCase("main"))
		{
			mainMethod = currMeth;
		}
	}
	
	@Override
	public void visit(MethodDecl methDecl)
	{
		Tab.chainLocalSymbols(currMeth);
		Tab.closeScope();
		
		if(currMeth.getType() != Tab.noType && !returnHappened)
		{
			report_error("Ne postoji return u ne-void metodi", methDecl);
		}
		
		currMeth = null;
		returnHappened = false;
	}
	
	@Override 
	public void visit(FormPars_nb formPars)
	{
		Obj obj = null;
		
		if(currMeth == null)
		{
			report_error("Formalni parametri van metode", formPars);
		}
		
		else
		{
			obj = Tab.currentScope.findSymbol(formPars.getI2());
		}
		
		if(obj == null || obj == Tab.noObj)
		{
			obj = Tab.insert(Obj.Var, formPars.getI2(), currentType);
			obj.setFpPos(1);
			currMeth.setLevel(currMeth.getLevel() + 1);
		}
		
		else
		{
			report_error("Formalni parametar je vec definisan", formPars);
		}
	}
	
	@Override 
	public void visit(FormPars_b formPars)
	{
		Obj obj = null;
		
		if(currMeth == null)
		{
			report_error("Formalni parametri van metode", formPars);
		}
		
		else
		{
			obj = Tab.currentScope.findSymbol(formPars.getI2());
		}
		
		if(obj == null || obj == Tab.noObj)
		{
			obj = Tab.insert(Obj.Var, formPars.getI2(), new Struct(Struct.Array, currentType));
			obj.setFpPos(1);
			currMeth.setLevel(currMeth.getLevel() + 1);
		}
		
		else
		{
			report_error("Formalni parametar je vec definisan", formPars);
		}
	}

	
	@Override 
	public void visit(EnumDeclName enumName)
	{
		Obj obj = Tab.find(enumName.getI1());
		
		if(obj != Tab.noObj)
		{
			report_error("Dati tip podatka vec postoji", enumName);	
		}
		
		currEnum = Tab.insert(Obj.Type, enumName.getI1(), new Struct(Struct.Enum));
		Tab.openScope();
		
		enumSet = new HashSet<Integer>();
		enumConst = 0;
	}
	
	
	@Override 
	public void visit(EnumDeclList enumDecl)
	{
		Tab.chainLocalSymbols(currEnum);
		Tab.closeScope();
		currEnum = null;
	}

	
	@Override 
	public void visit(EnumDecl_i enumDecl)
	{
		Obj obj = Tab.currentScope.findSymbol(enumDecl.getI1());
		
		if(obj != null)
		{
			report_error("Data enum konstanta vec postoji", enumDecl);	
		}
		
		if(enumSet.contains(enumConst))
		{
			report_error("Enum konstanta sa datom vrednoscu vec postoji", enumDecl);
		}
		
		Obj enumC = Tab.insert(Obj.Con, enumDecl.getI1(), Tab.intType);
		enumC.setAdr(enumConst);
		enumSet.add(enumConst++);
	}
	
	@Override 
	public void visit(EnumDecl_ia enumDecl)
	{
		Obj obj = Tab.currentScope.findSymbol(enumDecl.getI1());
		
		if(obj != null)
		{
			report_error("Data enum konstanta vec postoji", enumDecl);	
		}
		
		if(enumSet.contains(enumDecl.getN2()))
		{
			report_error("Enum konstanta sa datom vrednoscu vec postoji", enumDecl);
		}
		
		Obj enumC = Tab.insert(Obj.Con, enumDecl.getI1(), Tab.intType);
		enumC.setAdr(enumDecl.getN2());
		
		enumConst = enumDecl.getN2() + 1;
		enumSet.add(enumDecl.getN2());
	}
	
	@Override
	public void visit(UFactor_c fac)
	{
		fac.struct = Tab.charType;
	}
	
	@Override
	public void visit(UFactor_n fac)
	{
		fac.struct = Tab.intType;
	}
	
	@Override
	public void visit(UFactor_b fac)
	{
		fac.struct = boolType;
	}
	
	@Override
	public void visit(UFactor_dv fac)
	{
		fac.struct = fac.getDesignator().obj.getType();
	}
	
	@Override
	public void visit(UFactor_nte fac)
	{
		if(!isInt(fac.getExpr().struct))
		{
			report_error("Velicina niza nije int", fac);
			fac.struct = Tab.noType;
		}
		
		else
		{
			fac.struct = new Struct(Struct.Array, currentType);
		}
	}
	
	@Override
	public void visit(UFactor_e fac)
	{
		fac.struct = fac.getExpr().struct;
	}
	
	@Override
	public void visit(UFactor_d fac)
	{
		if(fac.getDesignator().obj.getKind() != Obj.Meth)
		{
			report_error("Poziv metode ne poziva metodu ", fac);
			fac.struct = Tab.noType;
		}
		
		else
		{
			fac.struct = fac.getDesignator().obj.getType();
			
			
			List<Struct> fpList = new ArrayList<>();
				
			for(Obj loc: fac.getDesignator().obj.getLocalSymbols())
			{
				if(loc.getKind() == Obj.Var && loc.getLevel() == 1 && loc.getFpPos() == 1)
				{
					 fpList.add(loc.getType());
				}
			}
				
			ActParsTraverse apt = new ActParsTraverse();
			fac.getActParsList().traverseBottomUp(apt);
			List<Struct> apl = apt.finalActParsList;
			
			if(fac.getDesignator().obj.getName().equals("len"))
		    {
		        if(apl.size() != 1 || apl.get(0).getKind() != Struct.Array)
		        {
		            report_error("Metoda len zahteva tacno jedan argument tipa niz", fac);
		        }
		    }
			
			else if(fac.getDesignator().obj.getName().equals("chr")) 
			{  
			    if(apl.size() != 1 || apl.get(0) != Tab.intType) 
			    {
			        report_error("Metoda chr zahteva tacno jedan argument tipa int", fac);
			    }
			} 
			
			else if(fac.getDesignator().obj.getName().equals("ord")) 
			{  
			    if(apl.size() != 1 || apl.get(0) != Tab.charType) 
			    {
			        report_error("Metoda ord zahteva tacno jedan argument tipa char", fac);
			    }
			}
			
			else
			{
				if(fpList.size() != apl.size())
				{
					report_error("Razlicit broj formalnih i iskoriscenih parametara metode", fac);				
				}
				
				else
				{
					for(int i = 0; i < fpList.size(); i++)
					{
						if(!isAssignableTo(apl.get(i), fpList.get(i)))
						{
							report_error("Razliciti tipovi formalnih i iskoriscenih parametara metode", fac);
							break;
						}
					}
			
				}
			
			}
			
		 }
	}
	
	
	@Override
	public void visit(Factor fac)
	{
		if(fac.getUnary() instanceof Unary_m)
		{
			if(isInt(fac.getUFactor().struct))
			{
				fac.struct = Tab.intType;
			}
			
			else
			{
				report_error("Minus ispred vrednosti koja nije tipa int", fac);
				fac.struct = Tab.noType;
			}
		}
		
		else
		{
			fac.struct = fac.getUFactor().struct;
		}
	}
	
	@Override
	public void visit(Designator_i des)
	{
		Obj obj = Tab.find(des.getI1());
		
		if(obj == Tab.noObj)
		{
			report_error("Varijabla je nedefinisana", des);
			des.obj = Tab.noObj;
		}
		
		else if(obj.getKind() != Obj.Var && obj.getKind() != Obj.Con && obj.getKind() != Obj.Meth)
		{
			report_error("Varijabla nije tipa var ili con", des);
		}
		
		else
		{
			des.obj = obj;
			
			String kind = "";
	        if(obj.getKind() == Obj.Con) kind = "Konstanta";
	        else if(obj.getKind() == Obj.Var && obj.getLevel() == 0) kind = "Globalna promenljiva";
	        else if(obj.getKind() == Obj.Var && obj.getLevel() > 0 && obj.getFpPos() > 0) kind = "Formalni argument";
	        else if(obj.getKind() == Obj.Var && obj.getLevel() > 0 && obj.getFpPos() == 0) kind = "Lokalna promenljiva";
	        
	        if(!kind.equals("")) 
	        {
	             report_info("Pretraga na " + des.getLine() + "(" + des.getI1() + "), nadjeno " + kind + " " + des.getI1() + " " + printObjNode(obj), null);
	        }
		}
	
	}
	
	
	@Override
	public void visit(DesignatorName des)
	{
		 Obj obj = Tab.find(des.getI1());
		 
	     if (obj == Tab.noObj) 
	     {
	            report_error("Ime nije deklarisano", des);
	            des.obj = Tab.noObj;
	     }
	     
	     else 
	     {
	            des.obj = obj;
	            
	            if(obj.getKind() == Obj.Meth) 
	            {
	                report_info("Pretraga na " + des.getLine() + "(" + des.getI1() + "), nadjen poziv globalne funkcije " + des.getI1(), null);
	            }

	     }
	}
	
	@Override
    public void visit(Designator_arr des) 
	{
        Obj arrayObj = des.getDesignatorName().obj;
        
        if (arrayObj.getType().getKind() != Struct.Array) 
        {
            report_error("Identifikator nije tipa niz", des);
            des.obj = Tab.noObj;
        } 
        
        else if (!isInt(des.getExpr().struct)) 
        {
            report_error("Indeks niza nije int vrednost", des);
            des.obj = Tab.noObj;
        } 
        
        else 
        {
            des.obj = new Obj(Obj.Elem, arrayObj.getName() + "[ind]", arrayObj.getType().getElemType());
            
            report_info("Pretraga na " + des.getLine() + "(" + arrayObj.getName() + "), nadjen pristup elementu niza", null);
        }
    }
	
	
	@Override
    public void visit(Designator_enum des) 
	{
        Obj enumObj = des.getDesignatorName().obj;
        String constName = des.getI2(); 

        if (enumObj.getKind() != Obj.Type || enumObj.getType().getKind() != Struct.Enum) 
        {
            report_error("Neispravan tip enum", des);
            des.obj = Tab.noObj;
        }

        Obj foundConst = null;
        for (Obj localObj : enumObj.getLocalSymbols()) 
        {
            if (localObj.getName().equals(constName)) 
            {
                foundConst = localObj;
                break;
            }
        }

        if (foundConst == null) 
        {
            report_error("Enum ne sadrzi datu konstantu", des);
            des.obj = Tab.noObj;
        } 
        
        else 
        {
            des.obj = foundConst;
        }
    }
	
	@Override
    public void visit(Designator_length des) 
	{
        Obj arrayObj = des.getDesignatorName().obj;
        
        if (arrayObj.getType().getKind() != Struct.Array) 
        {
            report_error("Length se moze pozivati samo nad tipom niz", des);
            des.obj = Tab.noObj;
        } 
        
        else 
        {
            des.obj = new Obj(Obj.Fld, "length", Tab.intType);
        }
    }
	
	@Override
	public void visit(MulopFactor_f mul)
	{
		mul.struct = mul.getFactor().struct;
	}
	
	@Override
	public void visit(MulopFactor_mf mul)
	{
		Struct s1 = mul.getMulopFactor().struct;
		Struct s2 = mul.getFactor().struct;
		
		if(isInt(s1) && isInt(s2))
		{
			mul.struct = Tab.intType;
		}
		
		else
		{
			report_error("Mulop nad vrednostima koje nisu int", mul);
			mul.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(Term t)
	{
		t.struct = t.getMulopFactor().struct;
	}
	
	@Override
	public void visit(AddopTermList_t a)
	{
		a.struct = a.getTerm().struct;
	}
	
	@Override
	public void visit(AddopTermList_a a)
	{
		Struct s1 = a.getAddopTermList().struct;
		Struct s2 = a.getTerm().struct;
		
		if(isInt(s1) && isInt(s2))
		{
			a.struct = Tab.intType;
		}
		
		else
		{
			report_error("Addop nad vrednostima koje nisu int", a);
			a.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(Expr_atl e)
	{
		e.struct = e.getAddopTermList().struct;
	}
	
	@Override
	public void visit(DesignatorStatement_expr ds)
	{
		int dKind = ds.getDesignator().obj.getKind();
		
		if(dKind != Obj.Var && dKind != Obj.Elem)
		{
			report_error("Designator nije tipa var ili elem", ds);
		}
		
		else if(!isAssignableTo(ds.getExpr().struct, ds.getDesignator().obj.getType()))
		{
			report_error("Expr nije dodeljiv Designator-u", ds);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_inc ds)
	{
		int dKind = ds.getDesignator().obj.getKind();
		
		if(dKind != Obj.Var && dKind != Obj.Elem)
		{
			report_error("Designator nije tipa var ili elem - inc", ds);
		}
		
		else if(!isInt(ds.getDesignator().obj.getType()))
		{
			report_error("Inkrementiranje ne int vrednosti", ds);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_dec ds)
	{
		int dKind = ds.getDesignator().obj.getKind();
		
		if(dKind != Obj.Var && dKind != Obj.Elem)
		{
			report_error("Designator nije tipa var ili elem - dec", ds);
		}
		
		else if(!isInt(ds.getDesignator().obj.getType()))
		{
			report_error("Dekrementiranje ne int vrednosti", ds);
		}
	}
	
	@Override
	public void visit(SingleStatement_read ms)
	{
		int dKind = ms.getDesignator().obj.getKind();
		Struct type = ms.getDesignator().obj.getType();
		
		if(dKind != Obj.Var && dKind != Obj.Elem)
		{
			report_error("Designator nije tipa var ili elem - read", ms);
		}
		
		else if(!isInt(type) && type != Tab.charType && type != boolType)
		{
			report_error("Read ne int/char/bool vrednosti", ms);
		}
	}
	
	@Override
	public void visit(SingleStatement_print1 ms)
	{
		Struct type = ms.getExpr().struct;
		
		if(!isInt(type) && type != Tab.charType && type != boolType)
		{
			report_error("Print1 ne int/char/bool expr", ms);
		}
	}
	
	@Override
	public void visit(SingleStatement_print2 ms)
	{
		Struct type = ms.getExpr().struct;
		
		if(!isInt(type) && type != Tab.charType && type != boolType)
		{
			report_error("Print2 ne int/char/bool expr", ms);
		}
	}
	
	@Override
	public void visit(SingleStatement_return1 ms)
	{	
		if(currMeth != null)
		{
			if(currMeth.getType() != Tab.noType)
			{
				report_error("Void return u ne-void funkciji", ms);
			}
		}
		
		else
		{
			report_error("Return van metode", ms);
		}
		
		returnHappened = true;
	}
	
	@Override
	public void visit(SingleStatement_return2 ms)
	{	
		if(currMeth != null)
		{
			if(!isAssignableTo(ms.getExpr().struct, currMeth.getType()))
			{
				report_error("Return tip se ne poklapa sa tipom metode", ms);
			}
		}
		
		else
		{
			report_error("Return van metode", ms);
		}
		
		
		returnHappened = true;
	}
	
	@Override
	public void visit(DesignatorStatement_ap ds)
	{
		if(ds.getDesignator().obj.getKind() != Obj.Meth)
		{
			report_error("Poziv metode ne poziva metodu ", ds);
		}
		
		else
		{
			List<Struct> fpList = new ArrayList<>();
			
			for(Obj loc: ds.getDesignator().obj.getLocalSymbols())
			{
				if(loc.getKind() == Obj.Var && loc.getLevel() == 1 && loc.getFpPos() == 1)
				{
					 fpList.add(loc.getType());
				}
			}
			
			ActParsTraverse apt = new ActParsTraverse();
			ds.getActParsList().traverseBottomUp(apt);
			List<Struct> apl = apt.finalActParsList;
			
			if(ds.getDesignator().obj.getName().equals("len"))
		    {
		        if(apl.size() != 1 || apl.get(0).getKind() != Struct.Array)
		        {
		            report_error("Metoda len zahteva tacno jedan argument tipa niz", ds);
		        }
		    }
			
			else if(ds.getDesignator().obj.getName().equals("chr")) 
			{  
			    if(apl.size() != 1 || apl.get(0) != Tab.intType) 
			    {
			        report_error("Metoda chr zahteva tacno jedan argument tipa int", ds);
			    }
			} 
			
			else if(ds.getDesignator().obj.getName().equals("ord")) 
			{  
			    if(apl.size() != 1 || apl.get(0) != Tab.charType) 
			    {
			        report_error("Metoda ord zahteva tacno jedan argument tipa char", ds);
			    }
			}
			
			else
			{
				if(fpList.size() != apl.size())
				{
					report_error("Razlicit broj formalnih i iskoriscenih parametara metode", ds);
				}
			
				else
				{
					for(int i = 0; i < fpList.size(); i++)
					{
						if(!isAssignableTo(apl.get(i), fpList.get(i)))
						{
							report_error("Razliciti tipovi formalnih i iskoriscenih parametara metode", ds);
							break;
						}
					}
				}
			}
			
		}
	}
	
	@Override
	public void visit(ForNonTerm fnt)
	{
		forLoopNum++;
	}
	
	@Override
	public void visit(SwitchNonTerm snt)
	{
		switchNum++;
	    switchCaseStacks.push(new HashSet<>());
	}
	
	@Override
	public void visit(SingleStatement_for mf)
	{
		forLoopNum--;
	}
	
	
	@Override
	public void visit(SingleStatement_switch ms)
	{
		switchNum--;
	    switchCaseStacks.pop();
	    
	    if(!isInt(ms.getExpr().struct)) 
	    {
	        report_error("Izraz unutar switch naredbe mora biti tipa int", ms);
	    }
	}
	
	@Override
	public void visit(SingleStatement_break mb)
	{
		if(forLoopNum == 0 && switchNum == 0)
		{
			report_error("Break naredba van for ili case", mb);
		}
	}
	
	@Override
	public void visit(SingleStatement_continue mc)
	{
		if(forLoopNum == 0)
		{
			report_error("Continue naredba van for", mc);
		}
	}
	
	@Override
	public void visit(CondFact_a cf)
	{
		if(!cf.getAddopTermList().struct.equals(boolType))
		{
			report_error("Logicki operand nije bool tipa", cf);
			cf.struct = Tab.noType;
		}
		
		else
		{
			cf.struct = boolType;
		}
	}
	
	@Override
	public void visit(CondFact_ara cf)
	{
		Struct s1 = cf.getAddopTermList().struct;
		Struct s2 = cf.getAddopTermList1().struct;
		
		if(isCompatibleWith(s1, s2))
		{
			if(s1.isRefType() || s2.isRefType())
			{
				if(cf.getRelop() instanceof Relop_e || cf.getRelop() instanceof Relop_ne)
				{
					cf.struct = boolType;
				}
				
				else
				{
					report_error("Lose poredjenje ref (array) tipova", cf);
					cf.struct = Tab.noType;
				}
			}
			
			else
			{
				cf.struct = boolType;
			}	
		}
		
		else
		{
			report_error("Logicki operandi nisu kompatibilni", cf);
			cf.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(CondFactList_cf cfl)
	{
		cfl.struct = cfl.getCondFact().struct;
	}
	
	@Override
	public void visit(CondFactList_and cfl)
	{
		Struct s1 = cfl.getCondFact().struct;
		Struct s2 = cfl.getCondFactList().struct;
		
		if(s1.equals(boolType) && s2.equals(boolType))
		{
			cfl.struct = boolType;
		}
		
		else
		{
			report_error("And nad vrednostima koje nisu bool tipa", cfl);
			cfl.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(CondTerm ct)
	{
		ct.struct = ct.getCondFactList().struct;
	}
	
	@Override
	public void visit(CondTermList_ct ctl)
	{
		ctl.struct = ctl.getCondTerm().struct;
	}
	
	@Override
	public void visit(CondTermList_or  ctl)
	{
		Struct s1 = ctl.getCondTerm().struct;
		Struct s2 = ctl.getCondTermList().struct;
		
		if(s1.equals(boolType) && s2.equals(boolType))
		{
			ctl.struct = boolType;
		}
		
		else
		{
			report_error("Or nad vrednostima koje nisu bool tipa", ctl);
			ctl.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(Condition c)
	{
		c.struct = c.getCondTermList().struct;
		
		if(!c.struct.equals(boolType))
		{
			report_error("Condition nije bool tipa", c);
		}
	}
	
	@Override
	public void visit(CaseCondition c) 
	{
	    int caseVal = c.getN1();
	    Set<Integer> currentSwitchSet = switchCaseStacks.peek();
	    
	    if (currentSwitchSet.contains(caseVal)) 
	    {
	        report_error("Case labela sa datom vrednoscu je već definisana u ovom switch-u", c);
	    } 
	    
	    else 
	    {
	        currentSwitchSet.add(caseVal);
	    }
	}
	
	@Override
	public void visit(Expr_condition e)
	{
	    Struct t1 = e.getExpr().struct; 
	    Struct t2 = e.getExpr1().struct; 

	    if (!isCompatibleWith(t1, t2))
	    {
	        report_error("Izrazi u ternarnom operatoru moraju biti istog tipa", e);
	        e.struct = Tab.noType;
	    } 
	    
	    else 
	    {
	        e.struct = t1;
	    }
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
