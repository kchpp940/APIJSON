/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contract CallRecorder - 契约调用记录器
 * 用于验证方法调用顺序和参数
 */
public class CallRecorder {

    private static final ThreadLocal<CallRecorder> INSTANCE = new ThreadLocal<>();

    private final List<CallEntry> callHistory = new ArrayList<>();
    private final Map<String, Object> context = new HashMap<>();

    public static CallRecorder getInstance() {
        if (INSTANCE.get() == null) {
            INSTANCE.set(new CallRecorder());
        }
        return INSTANCE.get();
    }

    public static void reset() {
        INSTANCE.set(new CallRecorder());
    }

    public void record(String methodName, Object... args) {
        callHistory.add(new CallEntry(methodName, args));
    }

    public List<CallEntry> getCallHistory() {
        return new ArrayList<>(callHistory);
    }

    public CallEntry getLastCall() {
        return callHistory.isEmpty() ? null : callHistory.get(callHistory.size() - 1);
    }

    public int getCallCount(String methodName) {
        int count = 0;
        for (CallEntry entry : callHistory) {
            if (entry.methodName.equals(methodName)) {
                count++;
            }
        }
        return count;
    }

    public boolean isCalled(String methodName) {
        return getCallCount(methodName) > 0;
    }

    public CallEntry getFirstCall(String methodName) {
        for (CallEntry entry : callHistory) {
            if (entry.methodName.equals(methodName)) {
                return entry;
            }
        }
        return null;
    }

    public void putContext(String key, Object value) {
        context.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getContext(String key) {
        return (T) context.get(key);
    }

    public void assertCallOrder(String... expectedMethods) {
        int idx = 0;
        for (CallEntry entry : callHistory) {
            if (idx < expectedMethods.length && entry.methodName.equals(expectedMethods[idx])) {
                idx++;
            }
        }
        if (idx < expectedMethods.length) {
            StringBuilder sb = new StringBuilder();
            sb.append("期望调用顺序: ");
            for (String m : expectedMethods) {
                sb.append(m).append(" -> ");
            }
            sb.append("\n实际调用顺序: ");
            for (CallEntry e : callHistory) {
                sb.append(e.methodName).append(" -> ");
            }
            throw new ContractViolationException(
                "CALL_ORDER",
                "方法调用顺序",
                sb.toString()
            );
        }
    }

    public static class CallEntry {
        private final String methodName;
        private final Object[] args;
        private final long timestamp;

        public CallEntry(String methodName, Object[] args) {
            this.methodName = methodName;
            this.args = args;
            this.timestamp = System.nanoTime();
        }

        public String getMethodName() {
            return methodName;
        }

        public Object[] getArgs() {
            return args;
        }

        @SuppressWarnings("unchecked")
        public <T> T getArg(int index) {
            if (args == null || index >= args.length) {
                return null;
            }
            return (T) args[index];
        }

        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(methodName).append("(");
            if (args != null) {
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(args[i]);
                }
            }
            sb.append(")");
            return sb.toString();
        }
    }
}
