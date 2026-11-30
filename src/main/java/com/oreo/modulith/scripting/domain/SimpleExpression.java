package com.oreo.modulith.scripting.domain;

/** Pure comparison fallback; independent of Paper and script providers. */
public final class SimpleExpression {
    private SimpleExpression() {}

    public static boolean evaluate(String expr) {

        String[] operators = {">=", "<=", "!=", "==", ">", "<"};
        for (String op : operators) {
            int idx = expr.indexOf(op);
            if (idx < 0) continue;
            String left  = expr.substring(0, idx).trim();
            String right = expr.substring(idx + op.length()).trim();
            try {
                double l = Double.parseDouble(left);
                double r = Double.parseDouble(right);
                switch (op) {
                    case "==": return l == r;
                    case "!=": return l != r;
                    case ">=": return l >= r;
                    case "<=": return l <= r;
                    case ">":  return l > r;
                    case "<":  return l < r;
                }
            } catch (NumberFormatException e) {

                switch (op) {
                    case "==": return left.equalsIgnoreCase(right);
                    case "!=": return !left.equalsIgnoreCase(right);
                    default:   return false;
                }
            }
        }

        return !expr.isEmpty() && !expr.equalsIgnoreCase("false") && !expr.equals("0");
    }

}
