public class WriteStmt extends Stmt {
    private Expr out;

    @Override
    public String show() {
        return "write %s\n".formatted(out.show());
    }

    @Override
    public String tree(int depth) {
        return indent(depth) + "write\n%s".formatted(out.tree(depth + 1));
    }

    @Override
    public String def() {
        return null;
    }
}
