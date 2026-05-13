[Version]
Class=IEXPRESS
SEDVersion=3

[Options]
PackagePurpose=InstallApp
ShowInstallProgramWindow=1
HideExtractAnimation=1
UseLongFileName=1
InsideCompressed=0
CAB_FixedSize=0
CAB_ResvCodeSigning=0
RebootMode=N
InstallPrompt=%InstallPrompt%
DisplayLicense=%DisplayLicense%
FinishMessage=%FinishMessage%
TargetName=%TargetName%
FriendlyName=%FriendlyName%
AppLaunched=%AppLaunched%
PostInstallCmd=%PostInstallCmd%
AdminQuietInstCmd=%AdminQuietInstCmd%
UserQuietInstCmd=%UserQuietInstCmd%
SourceFiles=SourceFiles

[Strings]
InstallPrompt=
DisplayLicense=
FinishMessage=分布式停车管理系统启动器已安装完成！
TargetName=C:\Users\HJJ\Desktop\IMwzjsfather\ParkingSystem.exe
FriendlyName=分布式停车管理系统启动器
AppLaunched=cmd.exe /c start-all.bat
PostInstallCmd=
AdminQuietInstCmd=
UserQuietInstCmd=

[SourceFiles]
SourceFiles0=C:\Users\HJJ\Desktop\IMwzjsfather\

[SourceFiles0]
%FILE0%=,
start-all.bat=,
