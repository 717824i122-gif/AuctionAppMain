package AD;

		interface Animal{
			int mark=20;
			void sound();
		}
		class cat implements Animal{
			@Override
			public void sound() {
			System.out.println("Meow");
				}
		}
		
public class InterfaceDemo{
	public static void main(String[] args) {
		cat c1 = new cat();
		c1.sound();
		System.out.println(c1.mark);
		
}
}
