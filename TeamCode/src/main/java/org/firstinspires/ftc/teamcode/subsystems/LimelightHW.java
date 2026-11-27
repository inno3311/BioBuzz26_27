package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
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

   public Pose3D getLatestResult()
   {
      LLResult llResult = m_limelight3A.getLatestResult();

      if (llResult != null && llResult.isValid())
      {
         Pose3D pose3d = llResult.getBotpose();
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





}
