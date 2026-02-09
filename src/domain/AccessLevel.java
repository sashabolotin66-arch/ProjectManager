
package domain;

import service.*;
import java.util.Scanner;

public interface AccessLevel {
    ProjectCreator getProjectCreator(ProjectService service);
    boolean CanEdit();
    boolean CanCreateTasks();
    boolean CanEditStaff();
    Project Choosing(ProjectService service, User user, Scanner sc);
    Task ChoosingTask(Project project, User user, Scanner sc);
}
