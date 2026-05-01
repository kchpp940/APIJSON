/*Copyright (C) 2020 Tencent.  All rights reserved.

This source code is licensed under the Apache License Version 2.0.*/

package apijson.orm.test;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
    RequestMethodTest.class,
    PairTest.class,
    JSONResponseTest.class,
    JoinTest.class,
    PermissionOrderTest.class,
    CrossModuleIntegrationTest.class,
    AdvancedFeaturesTest.class
})
public class AllTests {
}
