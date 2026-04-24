// generated with ast extension for cup
// version 0.8
// 10/2/2026 20:56:0


package rs.ac.bg.etf.pp1.ast;

public class SingleStatement_for extends SingleStatement {

    private ForNonTerm ForNonTerm;
    private DesignatorStatementOpt DesignatorStatementOpt;
    private ForLoopStart ForLoopStart;
    private ConditionOpt ConditionOpt;
    private ForConditionDummy ForConditionDummy;
    private DesignatorStatementOpt DesignatorStatementOpt1;
    private ForUpdateDummy ForUpdateDummy;
    private Statement Statement;

    public SingleStatement_for (ForNonTerm ForNonTerm, DesignatorStatementOpt DesignatorStatementOpt, ForLoopStart ForLoopStart, ConditionOpt ConditionOpt, ForConditionDummy ForConditionDummy, DesignatorStatementOpt DesignatorStatementOpt1, ForUpdateDummy ForUpdateDummy, Statement Statement) {
        this.ForNonTerm=ForNonTerm;
        if(ForNonTerm!=null) ForNonTerm.setParent(this);
        this.DesignatorStatementOpt=DesignatorStatementOpt;
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.setParent(this);
        this.ForLoopStart=ForLoopStart;
        if(ForLoopStart!=null) ForLoopStart.setParent(this);
        this.ConditionOpt=ConditionOpt;
        if(ConditionOpt!=null) ConditionOpt.setParent(this);
        this.ForConditionDummy=ForConditionDummy;
        if(ForConditionDummy!=null) ForConditionDummy.setParent(this);
        this.DesignatorStatementOpt1=DesignatorStatementOpt1;
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.setParent(this);
        this.ForUpdateDummy=ForUpdateDummy;
        if(ForUpdateDummy!=null) ForUpdateDummy.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
    }

    public ForNonTerm getForNonTerm() {
        return ForNonTerm;
    }

    public void setForNonTerm(ForNonTerm ForNonTerm) {
        this.ForNonTerm=ForNonTerm;
    }

    public DesignatorStatementOpt getDesignatorStatementOpt() {
        return DesignatorStatementOpt;
    }

    public void setDesignatorStatementOpt(DesignatorStatementOpt DesignatorStatementOpt) {
        this.DesignatorStatementOpt=DesignatorStatementOpt;
    }

    public ForLoopStart getForLoopStart() {
        return ForLoopStart;
    }

    public void setForLoopStart(ForLoopStart ForLoopStart) {
        this.ForLoopStart=ForLoopStart;
    }

    public ConditionOpt getConditionOpt() {
        return ConditionOpt;
    }

    public void setConditionOpt(ConditionOpt ConditionOpt) {
        this.ConditionOpt=ConditionOpt;
    }

    public ForConditionDummy getForConditionDummy() {
        return ForConditionDummy;
    }

    public void setForConditionDummy(ForConditionDummy ForConditionDummy) {
        this.ForConditionDummy=ForConditionDummy;
    }

    public DesignatorStatementOpt getDesignatorStatementOpt1() {
        return DesignatorStatementOpt1;
    }

    public void setDesignatorStatementOpt1(DesignatorStatementOpt DesignatorStatementOpt1) {
        this.DesignatorStatementOpt1=DesignatorStatementOpt1;
    }

    public ForUpdateDummy getForUpdateDummy() {
        return ForUpdateDummy;
    }

    public void setForUpdateDummy(ForUpdateDummy ForUpdateDummy) {
        this.ForUpdateDummy=ForUpdateDummy;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ForNonTerm!=null) ForNonTerm.accept(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.accept(visitor);
        if(ForLoopStart!=null) ForLoopStart.accept(visitor);
        if(ConditionOpt!=null) ConditionOpt.accept(visitor);
        if(ForConditionDummy!=null) ForConditionDummy.accept(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.accept(visitor);
        if(ForUpdateDummy!=null) ForUpdateDummy.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ForNonTerm!=null) ForNonTerm.traverseTopDown(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.traverseTopDown(visitor);
        if(ForLoopStart!=null) ForLoopStart.traverseTopDown(visitor);
        if(ConditionOpt!=null) ConditionOpt.traverseTopDown(visitor);
        if(ForConditionDummy!=null) ForConditionDummy.traverseTopDown(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.traverseTopDown(visitor);
        if(ForUpdateDummy!=null) ForUpdateDummy.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ForNonTerm!=null) ForNonTerm.traverseBottomUp(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.traverseBottomUp(visitor);
        if(ForLoopStart!=null) ForLoopStart.traverseBottomUp(visitor);
        if(ConditionOpt!=null) ConditionOpt.traverseBottomUp(visitor);
        if(ForConditionDummy!=null) ForConditionDummy.traverseBottomUp(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.traverseBottomUp(visitor);
        if(ForUpdateDummy!=null) ForUpdateDummy.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("SingleStatement_for(\n");

        if(ForNonTerm!=null)
            buffer.append(ForNonTerm.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementOpt!=null)
            buffer.append(DesignatorStatementOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForLoopStart!=null)
            buffer.append(ForLoopStart.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConditionOpt!=null)
            buffer.append(ConditionOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForConditionDummy!=null)
            buffer.append(ForConditionDummy.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementOpt1!=null)
            buffer.append(DesignatorStatementOpt1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForUpdateDummy!=null)
            buffer.append(ForUpdateDummy.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [SingleStatement_for]");
        return buffer.toString();
    }
}
