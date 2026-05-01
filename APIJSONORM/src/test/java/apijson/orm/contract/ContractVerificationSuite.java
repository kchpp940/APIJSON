/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/


package apijson.orm.contract;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 核心链路契约验证套件
 * 
 * 这是 APIJSON 项目核心链路回归门禁的主入口类。
 * 用于验证 Parser、Verifier、SQLConfig、SQLExecutor、JSONResponse 之间的关键行为不发生漂移。
 * 
 * 验证的契约包括:
 * 1. 请求方法分发 (METHOD_DISPATCH)
 * 2. 登录/角色/内容校验顺序 (VERIFY_ORDER)
 * 3. 响应 code/msg/count 结构 (RESPONSE_STRUCTURE)
 * 4. SQL配置与别名解析 (SQL_CONFIG_PARSING)
 * 5. 数组/嵌套对象解析的结构稳定性 (ARRAY_NESTED_PARSING)
 * 6. SQL JOIN 与 APP JOIN 分流识别 (JOIN_SHUNT)
 * 7. 远程函数执行时机 (REMOTE_FUNCTION_TIMING)
 * 
 * 执行方式:
 * - Maven: mvn test -Pcontract-verification
 * - 或直接运行 main 方法
 */
public class ContractVerificationSuite {

    private static final PrintStream OUT = System.out;
    private static final PrintStream ERR = System.err;

    private final List<ContractTest> tests = new ArrayList<>();
    private final List<TestResult> results = new ArrayList<>();

    private int passedCount = 0;
    private int failedCount = 0;

    public interface ContractTest {
        String getContractId();
        String getContractName();
        void runTest() throws Exception;
    }

    public static class TestResult {
        private final String contractId;
        private final String contractName;
        private final boolean passed;
        private final String errorMessage;
        private final long durationMs;

        public TestResult(String contractId, String contractName, boolean passed,
                String errorMessage, long durationMs) {
            this.contractId = contractId;
            this.contractName = contractName;
            this.passed = passed;
            this.errorMessage = errorMessage;
            this.durationMs = durationMs;
        }

        public String getContractId() {
            return contractId;
        }

        public String getContractName() {
            return contractName;
        }

        public boolean isPassed() {
            return passed;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public long getDurationMs() {
            return durationMs;
        }
    }

    public ContractVerificationSuite() {
        registerTests();
    }

    private void registerTests() {
        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return MethodDispatchContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return MethodDispatchContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new MethodDispatchContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return VerifyOrderContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return VerifyOrderContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new VerifyOrderContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return ResponseStructureContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return ResponseStructureContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new ResponseStructureContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return SQLConfigParsingContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return SQLConfigParsingContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new SQLConfigParsingContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return ArrayNestedParsingContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return ArrayNestedParsingContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new ArrayNestedParsingContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return JoinShuntContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return JoinShuntContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new JoinShuntContractTest().runAllTests();
            }
        });

        tests.add(new ContractTest() {
            @Override
            public String getContractId() {
                return RemoteFunctionTimingContractTest.CONTRACT_ID;
            }

            @Override
            public String getContractName() {
                return RemoteFunctionTimingContractTest.CONTRACT_NAME;
            }

            @Override
            public void runTest() throws Exception {
                new RemoteFunctionTimingContractTest().runAllTests();
            }
        });
    }

    public boolean runAllTests() {
        OUT.println("╔══════════════════════════════════════════════════════════════╗");
        OUT.println("║           APIJSON 核心链路契约验证套件                           ║");
        OUT.println("║     验证 Parser/Verifier/SQLConfig/SQLExecutor/JSONResponse    ║");
        OUT.println("╚══════════════════════════════════════════════════════════════╝");
        OUT.println();

        OUT.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        OUT.println("已注册 " + tests.size() + " 个契约测试模块");
        OUT.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        OUT.println();

        passedCount = 0;
        failedCount = 0;
        results.clear();

        for (ContractTest test : tests) {
            runSingleTest(test);
        }

        printSummary();

        return failedCount == 0;
    }

    private void runSingleTest(ContractTest test) {
        OUT.println("【测试中】 " + test.getContractId() + " - " + test.getContractName());

        long startTime = System.currentTimeMillis();
        boolean passed = true;
        String errorMessage = null;

        CallRecorder.reset();

        try {
            test.runTest();
            passedCount++;
        } catch (ContractViolationException e) {
            passed = false;
            failedCount++;
            errorMessage = e.getMessage();
            ERR.println("  ✗ 契约冲突:");
            ERR.println("    ID: " + e.getContractId());
            ERR.println("    名称: " + e.getContractName());
            if (e.getExpected() != null) {
                ERR.println("    期望: " + e.getExpected());
                ERR.println("    实际: " + e.getActual());
            }
        } catch (Exception e) {
            passed = false;
            failedCount++;
            errorMessage = e.getClass().getName() + ": " + e.getMessage();
            ERR.println("  ✗ 执行异常: " + e.getClass().getName());
            ERR.println("    消息: " + e.getMessage());
        }

        long durationMs = System.currentTimeMillis() - startTime;

        results.add(new TestResult(
            test.getContractId(),
            test.getContractName(),
            passed,
            errorMessage,
            durationMs
        ));

        if (passed) {
            OUT.println("  ✓ 通过 (" + durationMs + "ms)");
        } else {
            OUT.println("  ✗ 失败 (" + durationMs + "ms)");
        }
        OUT.println();
    }

    private void printSummary() {
        OUT.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        OUT.println("【测试结果汇总】");
        OUT.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        OUT.println();

        for (TestResult result : results) {
            String status = result.isPassed() ? "✓" : "✗";
            OUT.println("  " + status + " " + result.getContractId() + " - " +
                result.getContractName() + " (" + result.getDurationMs() + "ms)");
        }

        OUT.println();
        OUT.println("  总计: " + tests.size() + " 个测试模块");
        OUT.println("  通过: " + passedCount + " 个");
        OUT.println("  失败: " + failedCount + " 个");
        OUT.println();

        if (failedCount > 0) {
            ERR.println("╔══════════════════════════════════════════════════════════════╗");
            ERR.println("║                         ⚠ 测试失败 ⚠                            ║");
            ERR.println("║                                                                 ║");
            ERR.println("║  核心链路契约被破坏！这表明关键行为发生了漂移。                    ║");
            ERR.println("║  请检查上述失败的测试项，并修复导致契约冲突的代码变更。            ║");
            ERR.println("╚══════════════════════════════════════════════════════════════╝");
        } else {
            OUT.println("╔══════════════════════════════════════════════════════════════╗");
            OUT.println("║                         ✓ 全部通过 ✓                            ║");
            OUT.println("║                                                                 ║");
            OUT.println("║  所有核心链路契约验证通过，关键行为未发生漂移。                    ║");
            OUT.println("╚══════════════════════════════════════════════════════════════╝");
        }
        OUT.println();
    }

    public List<TestResult> getResults() {
        return new ArrayList<>(results);
    }

    public int getPassedCount() {
        return passedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    /**
     * 主入口方法
     * 可以独立运行，也可以被 Maven 测试调用
     */
    public static void main(String[] args) {
        ContractVerificationSuite suite = new ContractVerificationSuite();
        boolean success = suite.runAllTests();

        if (!success) {
            System.exit(1);
        }
    }
}
