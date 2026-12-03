public class LetStmt extends Stmt {
    private String lValue = null;
    private Expr rValue = null;

    @Override
    public String show() {
        return "let %s = %s\n".formatted(lValue, rValue.show());
    }

    @Override
    public String tree(int depth) {
        return indent( depth ) + "let %s =\n%s".formatted(lValue, rValue.tree(depth + 1));
    }

    @Override
    public String def() {
        return lValue;
    }   
}
