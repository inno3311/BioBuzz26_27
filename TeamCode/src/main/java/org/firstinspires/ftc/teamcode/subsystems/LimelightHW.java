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

   private boolean m_isFound;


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



   //Checks if the left side of the Red Alliance HIVE (looking from Red Alliance toward HIVES)
   public boolean isLeftSideUp()
   {
      LLResult result = m_limelight3A.getLatestResult();

      if (result != null && result.isValid())
      {

         for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
         {
            int tagID = fiducial.getFiducialId();

            if (tagID >= 30 && tagID <= 33)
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
      LLResult result = m_limelight3A.getLatestResult();

      if (result != null && result.isValid())
      {

         for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
         {
            int tagID = fiducial.getFiducialId();

            if (tagID >= 34 && tagID <= 37)
            {
               return true;
            }

         }

      }

      return false;
   }

   public boolean isRedTagVisable()
   {
      LLResult result = m_limelight3A.getLatestResult();

      if (result != null && result.isValid())
      {

         for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
         {
            int tagID = fiducial.getFiducialId();

            if (tagID >= 30 && tagID <= 37)
            {
               return true;
            }

         }

      }

      return false;
   }


//   public boolean isBlueTagVisable()
//      {
//         if (result != null && result.isValid())
//         {
//
//            for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults())
//            {
//               int tagID = fiducial.getFiducialId();
//
//               if (tagID >= 38 && tagID <= 45)
//               {
//                  return true;
//               }
//
//            }
//
//         }
//
//         return false;
//      }



   public Pose3D getLatestResult()
   {
      LLResult result = m_limelight3A.getLatestResult();

      if (result != null && result.isValid())
      {
         Pose3D pose3d = result.getBotpose();
         return pose3d;
      }
      else
      {
         return null;
      }
   }


   /////////////////////////////////
   ///  Commands Functions
   /////////////////////////////////

   Command startLimelight = instant(this::start);
   Command isRightSideRedUp = instant(this::isRightSideUp);
   Command isLeftSideRedUp = instant(this::isLeftSideUp);
   Command isRadTagVisible = instant(this::isRedTagVisable);
}
