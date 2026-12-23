/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package campusevents.model.policy;

import campusevents.model.Registration;
import java.util.List;

/**
 *
 * @author Master
 */
public class FifoPriorityPolicy implements PriorityPolicy {

    @Override
    public Registration selectNext(List<Registration> waiting) {
        if (waiting == null || waiting.isEmpty()) {
            return null;
        }
        return waiting.get(0);
    }
}
