public class ReadStmt extends Stmt {
    private String lValue = null;

    @Override
    public String show() {
        return "read %s\n".formatted(lValue);
    }

    @Override
    public String tree(int depth) {
        return indent( depth ) + "read %s\n".formatted(lValue);
    }

    @Override
    public String def() {
        return lValue;
    }   
}
