// generated with ast extension for cup
// version 0.8
// 10/2/2026 20:56:0


package rs.ac.bg.etf.pp1.ast;

public class VarDeclListE_e extends VarDeclListE {

    public VarDeclListE_e () {
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDeclListE_e(\n");

        buffer.append(tab);
        buffer.append(") [VarDeclListE_e]");
        return buffer.toString();
    }
}
