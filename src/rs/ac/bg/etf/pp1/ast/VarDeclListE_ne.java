// generated with ast extension for cup
// version 0.8
// 10/2/2026 20:56:0


package rs.ac.bg.etf.pp1.ast;

public class VarDeclListE_ne extends VarDeclListE {

    private VarDeclListE VarDeclListE;
    private VarDeclList VarDeclList;

    public VarDeclListE_ne (VarDeclListE VarDeclListE, VarDeclList VarDeclList) {
        this.VarDeclListE=VarDeclListE;
        if(VarDeclListE!=null) VarDeclListE.setParent(this);
        this.VarDeclList=VarDeclList;
        if(VarDeclList!=null) VarDeclList.setParent(this);
    }

    public VarDeclListE getVarDeclListE() {
        return VarDeclListE;
    }

    public void setVarDeclListE(VarDeclListE VarDeclListE) {
        this.VarDeclListE=VarDeclListE;
    }

    public VarDeclList getVarDeclList() {
        return VarDeclList;
    }

    public void setVarDeclList(VarDeclList VarDeclList) {
        this.VarDeclList=VarDeclList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarDeclListE!=null) VarDeclListE.accept(visitor);
        if(VarDeclList!=null) VarDeclList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarDeclListE!=null) VarDeclListE.traverseTopDown(visitor);
        if(VarDeclList!=null) VarDeclList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarDeclListE!=null) VarDeclListE.traverseBottomUp(visitor);
        if(VarDeclList!=null) VarDeclList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDeclListE_ne(\n");

        if(VarDeclListE!=null)
            buffer.append(VarDeclListE.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDeclList!=null)
            buffer.append(VarDeclList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarDeclListE_ne]");
        return buffer.toString();
    }
}
