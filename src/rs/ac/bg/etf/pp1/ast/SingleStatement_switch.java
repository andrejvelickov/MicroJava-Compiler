// generated with ast extension for cup
// version 0.8
// 10/2/2026 20:56:0


package rs.ac.bg.etf.pp1.ast;

public class SingleStatement_switch extends SingleStatement {

    private SwitchNonTerm SwitchNonTerm;
    private Expr Expr;
    private SwitchExprDummy SwitchExprDummy;
    private CaseList CaseList;

    public SingleStatement_switch (SwitchNonTerm SwitchNonTerm, Expr Expr, SwitchExprDummy SwitchExprDummy, CaseList CaseList) {
        this.SwitchNonTerm=SwitchNonTerm;
        if(SwitchNonTerm!=null) SwitchNonTerm.setParent(this);
        this.Expr=Expr;
        if(Expr!=null) Expr.setParent(this);
        this.SwitchExprDummy=SwitchExprDummy;
        if(SwitchExprDummy!=null) SwitchExprDummy.setParent(this);
        this.CaseList=CaseList;
        if(CaseList!=null) CaseList.setParent(this);
    }

    public SwitchNonTerm getSwitchNonTerm() {
        return SwitchNonTerm;
    }

    public void setSwitchNonTerm(SwitchNonTerm SwitchNonTerm) {
        this.SwitchNonTerm=SwitchNonTerm;
    }

    public Expr getExpr() {
        return Expr;
    }

    public void setExpr(Expr Expr) {
        this.Expr=Expr;
    }

    public SwitchExprDummy getSwitchExprDummy() {
        return SwitchExprDummy;
    }

    public void setSwitchExprDummy(SwitchExprDummy SwitchExprDummy) {
        this.SwitchExprDummy=SwitchExprDummy;
    }

    public CaseList getCaseList() {
        return CaseList;
    }

    public void setCaseList(CaseList CaseList) {
        this.CaseList=CaseList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(SwitchNonTerm!=null) SwitchNonTerm.accept(visitor);
        if(Expr!=null) Expr.accept(visitor);
        if(SwitchExprDummy!=null) SwitchExprDummy.accept(visitor);
        if(CaseList!=null) CaseList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(SwitchNonTerm!=null) SwitchNonTerm.traverseTopDown(visitor);
        if(Expr!=null) Expr.traverseTopDown(visitor);
        if(SwitchExprDummy!=null) SwitchExprDummy.traverseTopDown(visitor);
        if(CaseList!=null) CaseList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(SwitchNonTerm!=null) SwitchNonTerm.traverseBottomUp(visitor);
        if(Expr!=null) Expr.traverseBottomUp(visitor);
        if(SwitchExprDummy!=null) SwitchExprDummy.traverseBottomUp(visitor);
        if(CaseList!=null) CaseList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("SingleStatement_switch(\n");

        if(SwitchNonTerm!=null)
            buffer.append(SwitchNonTerm.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Expr!=null)
            buffer.append(Expr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(SwitchExprDummy!=null)
            buffer.append(SwitchExprDummy.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CaseList!=null)
            buffer.append(CaseList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [SingleStatement_switch]");
        return buffer.toString();
    }
}
