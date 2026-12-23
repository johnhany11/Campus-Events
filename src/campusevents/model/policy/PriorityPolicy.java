/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package campusevents.model.policy;

import campusevents.model.Registration;
import java.util.List;

/**
 *
 * @author Master
 */
public interface PriorityPolicy {

    Registration selectNext(List<Registration> waiting);
}
