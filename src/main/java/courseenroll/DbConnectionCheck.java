package courseenroll;

import courseenroll.db.DatabaseConnection;
import courseenroll.db.DatabaseInit;

/*
    Debug connection checker
    mvn -q -f [PATH_TO_POM] -DskipTests org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=courseenroll.DbConnectionCheck
*/ 
public class DbConnectionCheck
{
    public static void main(String[] args)
    {
        DatabaseInit.run();
        DatabaseConnection db = DatabaseConnection.getInstance();
        boolean goodConnection = db.testConnection();

        if (goodConnection)
        {
            System.out.println("DB connection OK");
        }
        else
        {
            System.err.println("DB connection FAILED");
            System.exit(1);
        }
        db.closeConnection();
    }
}