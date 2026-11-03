/*
 * Copyright 2002-2026 SCOOP Software GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.copperengine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.copperengine.core.instrument.Transformed;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class WorkflowTransformationCheckTest {

    static class UntransformedWorkflow extends Workflow<String> {
        private static final long serialVersionUID = 1L;
        boolean mainExecuted;

        @Override
        public void main() throws Interrupt {
            mainExecuted = true;
        }

        String helper() {
            return "helper:" + getData();
        }
    }

    @Transformed
    static class AnnotatedWorkflow extends Workflow<String> {
        private static final long serialVersionUID = 1L;

        @Override
        public void main() throws Interrupt {
        }
    }

    @AfterEach
    public void restoreDefault() {
        Workflow.setTransformationEnforced(true);
    }

    @Test
    public void transformationIsEnforcedByDefault() {
        assertTrue(Workflow.isTransformationEnforced());
        CopperRuntimeException e = assertThrows(CopperRuntimeException.class, UntransformedWorkflow::new);
        assertTrue(e.getMessage().contains("has not been transformed"), e.getMessage());
    }

    @Test
    public void transformedClassIsAlwaysAccepted() {
        assertDoesNotThrow(AnnotatedWorkflow::new);
        Workflow.setTransformationEnforced(false);
        assertDoesNotThrow(AnnotatedWorkflow::new);
    }

    @Test
    public void untransformedClassIsAcceptedWhenCheckIsDisabled() throws Interrupt {
        Workflow.setTransformationEnforced(false);
        assertFalse(Workflow.isTransformationEnforced());

        UntransformedWorkflow wf = new UntransformedWorkflow();
        wf.setData("data");
        assertEquals("helper:data", wf.helper());
        wf.main();
        assertTrue(wf.mainExecuted);
    }

    @Test
    public void reenablingTheCheckRejectsUntransformedClassesAgain() {
        Workflow.setTransformationEnforced(false);
        assertDoesNotThrow(UntransformedWorkflow::new);
        Workflow.setTransformationEnforced(true);
        assertThrows(CopperRuntimeException.class, UntransformedWorkflow::new);
    }
}
