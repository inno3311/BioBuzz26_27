package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimelightHW
{

   // Name used for the hardware map and general ID.
   private String m_name;

   // Save a copy of the OpMode to gain access to telemetry, hardwareMap and controllers
   private OpMode m_OpMode = null;

   //
   private Limelight3A m_limelight3A;


   /**
    * Constructor
    * @param opMode Robot OpMode object
    * @param name Name of the Mapped hardware device
    */
   public LimelightHW(OpMode opMode, String name)
   {
      //super(opMode);
      this.m_name = name;
      this.m_OpMode = opMode;
      init();
   }

   /**
    * Init the hardware device
    */
   public void init()
   {
      m_OpMode.telemetry.log().add("Adding: ", m_name);

      m_limelight3A = m_OpMode.hardwareMap.get(Limelight3A.class, m_name);
      start();
   }

   /////////////////////////////////
   ///  Interface Controls
   /////////////////////////////////

   public void start()
   {
      m_limelight3A.pipelineSwitch(0);
      m_limelight3A.start();
   }

   LLResult result = m_limelight3A.getLatestResult();

   //Checks if the left side of the Red Alliance HIVE (looking from Red Alliance toward HIVES)
   public boolean isLeftSideUp()
   {
      if (result != null && result.isValid())
      {

         for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
         {
            int tagID = fiducial.getFiducialId();

            if (tagID == 30)
            {
               return true;
            }
            else if (tagID == 31)
            {
               return true;
            }
            else if (tagID == 32)
            {
               return true;
            }
            else if (tagID == 33)
            {
               return true;
            }
            else
            {
               return false;
            }

         }

      }

      return false;
   }

   //Checks if the right side of the Red Alliance HIVE (looking from Red Alliance toward HIVES)
   public boolean isRightSideUp()
   {
      if (result != null && result.isValid())
      {

         for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
         {
            int tagID = fiducial.getFiducialId();

            if (tagID == 34)
            {
               return true;
            }
            else if (tagID == 35)
            {
               return true;
            }
            else if (tagID == 36)
            {
               return true;
            }
            else if (tagID == 37)
            {
               return true;
            }
            else
            {
               return false;
            }

         }

      }

      return false;
   }

//   public Pose3D getLatestResult()
//   {
//
//      if (result != null && result.isValid())
//      {
//         Pose3D pose3d = result.getBotpose();
//         return pose3d;
//      }
//      else
//      {
//         return null;
//      }
//   }


   /////////////////////////////////
   ///  Commands Functions
   /////////////////////////////////

   Command startLimelight = instant(this::start);
   Command isRightSideRedUp = instant(this::isRightSideUp);
   Command isLeftSideRedUp = instant(this::isLeftSideUp);
}
